package com.jairo.qa.bdd.support;

import org.openqa.selenium.WebDriver;

/**
 * Navegador del escenario. PicoContainer crea una instancia por escenario y la inyecta en los
 * hooks y en todas las clases de pasos, así que no hacen falta variables estáticas.
 */
public class Browser {

    public static final String BASE_URL = System.getProperty("baseUrl", "https://www.saucedemo.com");

    private WebDriver driver;

    /** Se abre la primera vez que un paso lo necesita. */
    public WebDriver driver() {
        if (driver == null) driver = DriverFactory.create();
        return driver;
    }

    boolean isOpen() {
        return driver != null;
    }

    void close() {
        if (driver != null) driver.quit();
        driver = null;
    }
}
