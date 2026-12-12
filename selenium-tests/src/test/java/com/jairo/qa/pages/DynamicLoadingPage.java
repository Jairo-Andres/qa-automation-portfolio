package com.jairo.qa.pages;

import com.jairo.qa.support.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** El texto aparece ~5 s después de pulsar Start: prueba de esperas explícitas. */
public class DynamicLoadingPage extends BasePage {

    private static final By START = By.cssSelector("#start button");
    private static final By FINISH = By.cssSelector("#finish h4");

    public DynamicLoadingPage(WebDriver driver) {
        super(driver);
    }

    /** example = 1 (elemento oculto que se muestra) o 2 (elemento que se crea después). */
    public DynamicLoadingPage open(int example) {
        driver.get(BaseTest.BASE_URL + "/dynamic_loading/" + example);
        return this;
    }

    public String startAndGetResult() {
        click(START);
        return visible(FINISH).getText();
    }
}
