package com.jairo.qa.bdd.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Cabecera y menú comunes a toda la tienda, con esperas explícitas. */
public abstract class BasePage {

    private static final By TITLE = dataTest("title");
    private static final By CART_LINK = dataTest("shopping-cart-link");
    private static final By CART_BADGE = dataTest("shopping-cart-badge");
    private static final By MENU = By.id("react-burger-menu-btn");
    private static final By LOGOUT = By.id("logout_sidebar_link");
    protected static final By ITEM_NAME = dataTest("inventory-item-name");

    protected final WebDriver driver;
    private final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /** La tienda marca sus elementos con data-test: no cambian aunque cambie el diseño. */
    protected static By dataTest(String value) {
        return By.cssSelector("[data-test='" + value + "']");
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        visible(locator).sendKeys(text);
    }

    /** Espera a que el título de la página sea el indicado. */
    public void waitForTitle(String title) {
        wait.until(ExpectedConditions.textToBe(TITLE, title));
    }

    public void openCart() {
        click(CART_LINK);
        waitForTitle("Your Cart");
    }

    /** Número del contador del carrito; la tienda no lo muestra cuando está vacío. */
    public int cartCount() {
        List<WebElement> badge = driver.findElements(CART_BADGE);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.get(0).getText());
    }

    public void logout() {
        click(MENU);
        click(LOGOUT);
    }

    public List<String> productNames() {
        return driver.findElements(ITEM_NAME).stream().map(WebElement::getText).toList();
    }
}
