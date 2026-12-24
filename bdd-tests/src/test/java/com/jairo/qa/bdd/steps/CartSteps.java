package com.jairo.qa.bdd.steps;

import com.jairo.qa.bdd.pages.CartPage;
import com.jairo.qa.bdd.pages.CatalogPage;
import com.jairo.qa.bdd.support.Browser;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CartSteps {

    private final Browser browser;

    public CartSteps(Browser browser) {
        this.browser = browser;
    }

    @Dado("que tengo en el carrito {productos}")
    public void addToCart(List<String> products) {
        CatalogPage catalog = new CatalogPage(browser.driver());
        products.forEach(catalog::addToCart);
        assertThat(catalog.cartCount()).as("contador del carrito").isEqualTo(products.size());
    }

    @Dado("que mi carrito está vacío")
    public void cartIsEmpty() {
        assertThat(new CatalogPage(browser.driver()).cartCount()).as("contador del carrito").isZero();
    }

    @Cuando("quito {string} del carrito")
    public void removeFromCart(String product) {
        CartPage cart = new CartPage(browser.driver());
        cart.openCart();
        cart.remove(product);
    }

    @Entonces("mi carrito contiene {productos}")
    public void cartContains(List<String> products) {
        CartPage cart = new CartPage(browser.driver());
        cart.openCart();
        assertThat(cart.productNames()).containsExactlyInAnyOrderElementsOf(products);
        assertThat(cart.cartCount()).as("contador del carrito").isEqualTo(products.size());
    }

    @Entonces("el carrito queda vacío")
    public void cartEndsEmpty() {
        CartPage cart = new CartPage(browser.driver());
        cart.openCart();
        assertThat(cart.productNames()).as("productos en el carrito").isEmpty();
        assertThat(cart.cartCount()).as("contador del carrito").isZero();
    }

    @Entonces("no puedo iniciar la compra")
    public void checkoutIsBlocked() {
        CartPage cart = new CartPage(browser.driver());
        cart.openCart();
        assertThat(cart.canCheckout()).as("botón Checkout habilitado con el carrito vacío").isFalse();
    }
}
