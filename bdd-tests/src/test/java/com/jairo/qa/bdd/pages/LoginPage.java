package com.jairo.qa.bdd.pages;

import com.jairo.qa.bdd.support.Browser;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    // Contraseña pública de la demo: aparece en la propia página de login
    private static final String PASSWORD = "secret_sauce";
    private static final By USERNAME = dataTest("username");
    private static final By PASSWORD_FIELD = dataTest("password");
    private static final By SUBMIT = dataTest("login-button");
    private static final By ERROR = dataTest("error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(Browser.BASE_URL);
        return this;
    }

    public void loginAs(String user) {
        type(USERNAME, user);
        type(PASSWORD_FIELD, PASSWORD);
        click(SUBMIT);
        waitForTitle("Products");
    }

    public String errorMessage() {
        return visible(ERROR).getText();
    }

    public boolean isDisplayed() {
        return visible(SUBMIT).isDisplayed();
    }
}
