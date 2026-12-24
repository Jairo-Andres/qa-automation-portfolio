package com.jairo.qa.movil.screens;

import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Step;

public class LoginScreen extends BaseScreen {

    public LoginScreen(AndroidDriver driver) {
        super(driver);
    }

    @Step("Iniciar sesión como {user}")
    public void login(String user, String password) {
        visible(id("loginBtn"));
        type("nameET", user);
        type("passwordET", password);
        scrollTo("loginBtn").click();
    }

    public boolean showsMessage(String message) {
        return visible(text(message)).isDisplayed();
    }
}
