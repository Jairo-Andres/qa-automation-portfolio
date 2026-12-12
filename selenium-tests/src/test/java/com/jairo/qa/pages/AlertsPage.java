package com.jairo.qa.pages;

import com.jairo.qa.support.BaseTest;
import org.openqa.selenium.Alert;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class AlertsPage extends BasePage {

    private static final By ALERT_BTN = By.cssSelector("button[onclick='jsAlert()']");
    private static final By CONFIRM_BTN = By.cssSelector("button[onclick='jsConfirm()']");
    private static final By PROMPT_BTN = By.cssSelector("button[onclick='jsPrompt()']");
    private static final By RESULT = By.id("result");

    public AlertsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Abrir la página de alertas")
    public AlertsPage open() {
        driver.get(BaseTest.BASE_URL + "/javascript_alerts");
        return this;
    }

    private Alert waitForAlert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    @Step("Abrir el alert y aceptarlo")
    public String acceptAlert() {
        click(ALERT_BTN);
        Alert alert = waitForAlert();
        String text = alert.getText();
        alert.accept();
        return text;
    }

    @Step("Responder el confirm (aceptar = {accept})")
    public void answerConfirm(boolean accept) {
        click(CONFIRM_BTN);
        Alert alert = waitForAlert();
        if (accept) alert.accept(); else alert.dismiss();
    }

    @Step("Escribir '{text}' en el prompt")
    public void answerPrompt(String text) {
        click(PROMPT_BTN);
        Alert alert = waitForAlert();
        alert.sendKeys(text);
        alert.accept();
    }

    public String result() {
        return visible(RESULT).getText();
    }
}
