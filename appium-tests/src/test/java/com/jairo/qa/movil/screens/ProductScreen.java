package com.jairo.qa.movil.screens;

import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Step;

public class ProductScreen extends BaseScreen {

    public ProductScreen(AndroidDriver driver) {
        super(driver);
    }

    public String name() {
        return textOf("productTV");
    }

    @Step("Elegir {units} unidades y añadirlas al carrito")
    public ProductScreen addToCart(int units) {
        for (int i = 1; i < units; i++) {
            scrollTo("plusIV").click();
        }
        scrollTo("cartBt").click();
        visible(id("cartTV"));     // contador del carrito
        return this;
    }

    public String cartBadge() {
        return textOf("cartTV");
    }
}
