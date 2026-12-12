package com.jairo.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Utilidades comunes: esperas explícitas en lugar de Thread.sleep o esperas implícitas. */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /**
     * Espera a que la página se recargue: el elemento de la página anterior deja de existir.
     * No se usa ExpectedConditions.stalenessOf porque Chrome, en mitad de la navegación, a veces
     * lanza "Node with given id does not belong to the document" en lugar de StaleElementReferenceException.
     */
    protected void waitForReload(WebElement oldElement) {
        wait.until(d -> {
            try {
                oldElement.isEnabled();
                return false;
            } catch (WebDriverException gone) {   // incluye StaleElementReferenceException
                return true;
            }
        });
    }

    /** Espera a que el documento termine de cargar; un clic durante la carga puede perderse. */
    protected void waitForPageLoad() {
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    protected void type(By locator, String text) {
        WebElement el = visible(locator);
        el.clear();
        el.sendKeys(text);
    }
}
