package com.jairo.qa.bdd.steps;

import com.jairo.qa.bdd.pages.CartPage;
import com.jairo.qa.bdd.pages.CheckoutPage;
import com.jairo.qa.bdd.support.Browser;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class CheckoutSteps {

    private final Browser browser;

    public CheckoutSteps(Browser browser) {
        this.browser = browser;
    }

    @Cuando("inicio la compra")
    public void startCheckout() {
        CartPage cart = new CartPage(browser.driver());
        cart.openCart();
        cart.checkout();
    }

    @Cuando("llego al resumen del pedido")
    public void goToSummary() {
        startCheckout();
        CheckoutPage checkout = checkout();
        checkout.fillShipping("Ana", "García", "110111");
        checkout.waitForSummary();
    }

    @Cuando("cancelo")
    public void cancel() {
        checkout().cancel();
    }

    @Cuando("confirmo el pedido")
    public void finish() {
        checkout().finish();
    }

    @Entonces("vuelvo a la página {string}")
    public void backTo(String title) {
        checkout().waitForTitle(title);
    }

    @Entonces("el subtotal es {precio}, el impuesto {precio} y el total {precio}")
    public void summaryAmounts(BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
        CheckoutPage checkout = checkout();
        assertThat(checkout.subtotal()).as("subtotal").isEqualByComparingTo(subtotal);
        assertThat(checkout.tax()).as("impuesto").isEqualByComparingTo(tax);
        assertThat(checkout.total()).as("total").isEqualByComparingTo(total);
    }

    @Entonces("la tienda confirma el pedido")
    public void orderConfirmed() {
        assertThat(checkout().confirmation()).as("mensaje de confirmación").isEqualTo("Thank you for your order!");
    }

    private CheckoutPage checkout() {
        return new CheckoutPage(browser.driver());
    }
}
