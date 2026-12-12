package com.jairo.qa.pages;

import com.jairo.qa.support.BaseTest;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class TyposPage extends BasePage {

    private static final By PARAGRAPHS = By.cssSelector(".example p");

    public TyposPage(WebDriver driver) {
        super(driver);
    }

    @Step("Cargar la página de erratas")
    public TyposPage open() {
        driver.get(BaseTest.BASE_URL + "/typos");
        return this;
    }

    public String text() {
        visible(PARAGRAPHS);
        return driver.findElement(By.cssSelector(".example")).getText();
    }
}
