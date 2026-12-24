package com.jairo.qa.movil.screens;

import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Step;

public class CatalogScreen extends BaseScreen {

    public CatalogScreen(AndroidDriver driver) {
        super(driver);
    }

    public CatalogScreen waitUntilLoaded() {
        visible(id("productRV"));
        return this;
    }

    /** El primer producto por orden alfabético es "Sauce Labs Backpack". Solo la imagen responde al toque. */
    @Step("Abrir el primer producto del catálogo")
    public ProductScreen openFirstProduct() {
        tap(id("productIV"));
        return new ProductScreen(driver);
    }

    @Step("Abrir el login desde el menú")
    public LoginScreen openLogin() {
        openMenuOption("Log In");
        return new LoginScreen(driver);
    }
}
