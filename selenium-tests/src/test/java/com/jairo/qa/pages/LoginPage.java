package com.jairo.qa.pages;

import com.jairo.qa.support.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.cssSelector("button[type='submit']");
    private static final By FLASH = By.id("flash");
    private static final By LOGOUT = By.cssSelector("a[href='/logout']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(BaseTest.BASE_URL + "/login");
        return this;
    }

    public LoginPage loginAs(String user, String password) {
        type(USERNAME, user);
        type(PASSWORD, password);
        click(SUBMIT);
        return this;
    }

    public String flashMessage() {
        return visible(FLASH).getText();
    }

    public boolean isInSecureArea() {
        return driver.getCurrentUrl().endsWith("/secure") && visible(LOGOUT).isDisplayed();
    }

    public LoginPage logout() {
        click(LOGOUT);
        return this;
    }
}
