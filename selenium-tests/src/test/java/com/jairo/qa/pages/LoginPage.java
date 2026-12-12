package com.jairo.qa.pages;

import com.jairo.qa.support.BaseTest;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.cssSelector("button[type='submit']");
    private static final By FLASH = By.id("flash");
    private static final By LOGOUT = By.cssSelector("a[href='/logout']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Abrir la página de login")
    public LoginPage open() {
        driver.get(BaseTest.BASE_URL + "/login");
        return this;
    }

    @Step("Iniciar sesión como '{user}'")
    public LoginPage loginAs(String user,
                             @Param(name = "password", mode = Parameter.Mode.MASKED) String password) {
        type(USERNAME, user);
        type(PASSWORD, password);
        WebElement form = driver.findElement(By.id("login"));
        click(SUBMIT);
        waitForReload(form);   // el envío recarga la página
        waitForPageLoad();
        return this;
    }

    public String flashMessage() {
        return visible(FLASH).getText();
    }

    public boolean isInSecureArea() {
        return driver.getCurrentUrl().endsWith("/secure") && visible(LOGOUT).isDisplayed();
    }

    @Step("Cerrar sesión")
    public LoginPage logout() {
        waitForPageLoad();
        click(LOGOUT);
        // Esperar a estar de nuevo en /login: si no, se leería el mensaje del área segura
        wait.until(ExpectedConditions.urlContains("/login"));
        waitForPageLoad();
        return this;
    }
}
