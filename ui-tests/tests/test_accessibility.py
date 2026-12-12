"""Accesibilidad (WCAG 2.1 A/AA) con axe-core sobre las páginas que ya cubren los tests de UI.

- Los tests de WCAG fallan si aparece cualquier violación crítica o grave.
- Las buenas prácticas que hoy no se cumplen están registradas como bugs (BUG-06, BUG-07)
  y marcadas con xfail(strict=True): si alguien las corrige, el test avisa para quitar la marca.
- El detalle de cada auditoría queda en reports/accessibility/<página>.json.
"""
import pytest
from playwright.sync_api import Page, expect

from pages.cart_page import CartPage
from pages.inventory_page import InventoryPage
from pages.login_page import LoginPage
from support.axe import audit, blocking, describe

pytestmark = pytest.mark.a11y


def test_login_page_meets_wcag(login_page: LoginPage):
    violations = blocking(audit(login_page.page, "login"))
    assert not violations, "Violaciones WCAG críticas o graves:\n" + describe(violations)


def test_login_error_meets_wcag(login_page: LoginPage):
    login_page.login("", "")
    violations = blocking(audit(login_page.page, "login-error"))
    assert not violations, "Violaciones WCAG críticas o graves:\n" + describe(violations)


def test_inventory_page_meets_wcag(inventory_page: InventoryPage):
    violations = blocking(audit(inventory_page.page, "inventory"))
    assert not violations, "Violaciones WCAG críticas o graves:\n" + describe(violations)


def test_cart_and_checkout_meet_wcag(inventory_page: InventoryPage):
    inventory_page.add_to_cart("Sauce Labs Backpack")
    inventory_page.go_to_cart()
    cart = CartPage(inventory_page.page)
    violations = blocking(audit(cart.page, "cart"))
    cart.checkout()
    violations += blocking(audit(cart.page, "checkout"))
    assert not violations, "Violaciones WCAG críticas o graves:\n" + describe(violations)


def test_login_works_with_keyboard_only(page: Page):
    """WCAG 2.1.1 (Teclado): el login se completa sin ratón."""
    page.goto("/")
    page.keyboard.press("Tab")
    expect(page.locator("#user-name")).to_be_focused()
    page.keyboard.type("standard_user")
    page.keyboard.press("Tab")
    expect(page.locator("#password")).to_be_focused()
    page.keyboard.type("secret_sauce")
    page.keyboard.press("Enter")
    expect(page).to_have_url("/inventory.html")


@pytest.mark.xfail(strict=True, reason="BUG-06: ninguna página tiene un encabezado <h1>")
def test_pages_have_a_main_heading(login_page: LoginPage):
    found = audit(login_page.page, "login-best-practices", tags=["best-practice"])
    assert "page-has-heading-one" not in {v["id"] for v in found}


@pytest.mark.xfail(strict=True, reason="BUG-07: el mensaje de error del login usa un rol ARIA no permitido")
def test_login_error_uses_valid_aria(login_page: LoginPage):
    login_page.login("", "")
    found = audit(login_page.page, "login-error-best-practices", tags=["best-practice"])
    assert "aria-allowed-role" not in {v["id"] for v in found}
