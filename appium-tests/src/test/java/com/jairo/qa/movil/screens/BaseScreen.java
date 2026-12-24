package com.jairo.qa.movil.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Esperas explícitas, desplazamiento y cabecera común a todas las pantallas. */
public abstract class BaseScreen {

    private static final By MENU = id("menuIV");
    private static final By CART = id("cartRL");

    protected final AndroidDriver driver;
    private final WebDriverWait wait;

    protected BaseScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    protected static By id(String name) {
        return AppiumBy.id("com.saucelabs.mydemoapp.android:id/" + name);
    }

    protected static By text(String text) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + text + "\")");
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected String textOf(String id) {
        return visible(id(id)).getText();
    }

    protected void tap(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** Desplaza la pantalla hasta el elemento solo si todavía no está a la vista. */
    protected WebElement scrollTo(String id) {
        if (driver.findElements(id(id)).isEmpty()) {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView("
                            + "new UiSelector().resourceId(\"com.saucelabs.mydemoapp.android:id/" + id + "\"))"));
        }
        return visible(id(id));
    }

    protected void type(String id, String value) {
        WebElement field = scrollTo(id);
        field.clear();
        field.sendKeys(value);
        if (driver.isKeyboardShown()) driver.hideKeyboard();
    }

    protected void openMenuOption(String option) {
        tap(MENU);
        tap(text(option));
    }

    /** Abre el menú y comprueba si ofrece cerrar sesión. */
    public boolean isLoggedIn() {
        tap(MENU);
        wait.until(d -> !d.findElements(text("Log In")).isEmpty() || !d.findElements(text("Log Out")).isEmpty());
        return !driver.findElements(text("Log Out")).isEmpty();
    }

    public CartScreen openCart() {
        tap(CART);
        return new CartScreen(driver);
    }
}
