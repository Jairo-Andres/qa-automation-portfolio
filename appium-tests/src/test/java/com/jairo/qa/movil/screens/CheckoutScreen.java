package com.jairo.qa.movil.screens;

import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Step;

public class CheckoutScreen extends BaseScreen {

    public CheckoutScreen(AndroidDriver driver) {
        super(driver);
    }

    @Step("Rellenar los datos de envío")
    public CheckoutScreen fillShipping() {
        visible(text("Enter a shipping address"));
        type("fullNameET", "Ana Garcia");
        type("address1ET", "Calle 10 20-30");
        type("cityET", "Bogota");
        type("zipET", "110111");
        type("countryET", "Colombia");
        next();
        return this;
    }

    @Step("Rellenar los datos de pago")
    public CheckoutScreen fillPayment() {
        visible(text("Enter a payment method"));
        type("nameET", "Ana Garcia");
        type("cardNumberET", "4111111111111111");   // número de prueba público, no es una tarjeta real
        type("expirationDateET", "0330");
        type("securityCodeET", "123");
        next();
        return this;
    }

    public String total() {
        visible(text("Review your order"));
        return textOf("totalAmountTV");
    }

    @Step("Confirmar el pedido")
    public boolean placeOrder() {
        next();
        return visible(text("Checkout Complete")).isDisplayed();
    }

    private void next() {
        scrollTo("paymentBtn").click();
    }
}
