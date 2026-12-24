package com.jairo.qa.movil.screens;

import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Step;

public class CartScreen extends BaseScreen {

    public CartScreen(AndroidDriver driver) {
        super(driver);
    }

    public String items() {
        return textOf("itemsTV");
    }

    public String total() {
        return textOf("totalPriceTV");
    }

    /** Sin sesión iniciada, la app pide login antes de los datos de envío. */
    @Step("Pasar a la compra")
    public LoginScreen checkout() {
        visible(id("totalPriceTV"));
        tap(id("cartBt"));
        return new LoginScreen(driver);
    }
}
