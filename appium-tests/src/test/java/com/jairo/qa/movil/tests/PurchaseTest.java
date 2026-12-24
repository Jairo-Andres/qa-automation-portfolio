package com.jairo.qa.movil.tests;

import com.jairo.qa.movil.screens.CartScreen;
import com.jairo.qa.movil.screens.CheckoutScreen;
import com.jairo.qa.movil.screens.ProductScreen;
import com.jairo.qa.movil.support.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Móvil · Appium")
@Owner("Jairo Sierra")
@Feature("Compra")
@DisplayName("Compra móvil")
class PurchaseTest extends BaseTest {

    @Test
    @DisplayName("TC-APP-03 · Añadir varias unidades desde la ficha del producto")
    @Severity(SeverityLevel.CRITICAL)
    void tcApp03_severalUnits() {
        ProductScreen product = catalog.openFirstProduct();
        assertThat(product.name()).isEqualTo("Sauce Labs Backpack");
        product.addToCart(3);
        assertThat(product.cartBadge()).isEqualTo("3");

        CartScreen cart = product.openCart();
        assertThat(cart.items()).isEqualTo("3 Items");
        assertThat(cart.total()).isEqualTo("$ 89.97");
    }

    @Test
    @DisplayName("TC-APP-04 · El carrito se conserva al pasar la app a segundo plano")
    @Severity(SeverityLevel.NORMAL)
    void tcApp04_background() {
        ProductScreen product = catalog.openFirstProduct().addToCart(1);

        driver.runAppInBackground(Duration.ofSeconds(5));

        assertThat(product.openCart().items()).isEqualTo("1 Items");
    }

    @Test
    @DisplayName("TC-APP-05 · Compra completa con gastos de envío")
    @Severity(SeverityLevel.BLOCKER)
    void tcApp05_fullPurchase() {
        catalog.openFirstProduct().addToCart(1)
                .openCart().checkout()
                .login("bod@example.com", "10203040");

        CheckoutScreen checkout = new CheckoutScreen(driver).fillShipping().fillPayment();

        assertThat(checkout.total()).as("29.99 + 5.99 de envío").isEqualTo("$ 35.98");
        assertThat(checkout.placeOrder()).isTrue();
    }
}
