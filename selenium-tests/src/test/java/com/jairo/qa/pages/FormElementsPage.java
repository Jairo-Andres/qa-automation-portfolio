package com.jairo.qa.pages;

import com.jairo.qa.support.BaseTest;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Checkboxes (/checkboxes) y lista desplegable (/dropdown). */
public class FormElementsPage extends BasePage {

    private static final By CHECKBOXES = By.cssSelector("#checkboxes input[type='checkbox']");
    private static final By DROPDOWN = By.id("dropdown");

    public FormElementsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Abrir la página de checkboxes")
    public FormElementsPage openCheckboxes() {
        driver.get(BaseTest.BASE_URL + "/checkboxes");
        return this;
    }

    @Step("Abrir la lista desplegable")
    public FormElementsPage openDropdown() {
        driver.get(BaseTest.BASE_URL + "/dropdown");
        return this;
    }

    public List<WebElement> checkboxes() {
        visible(CHECKBOXES);
        return driver.findElements(CHECKBOXES);
    }

    @Step("Invertir el checkbox {index}")
    public void toggleCheckbox(int index) {
        checkboxes().get(index).click();
    }

    @Step("Elegir la opción '{visibleText}'")
    public void selectOption(String visibleText) {
        new Select(visible(DROPDOWN)).selectByVisibleText(visibleText);
    }

    public String selectedOption() {
        return new Select(visible(DROPDOWN)).getFirstSelectedOption().getText();
    }
}
