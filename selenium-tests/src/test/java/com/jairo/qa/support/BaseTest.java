package com.jairo.qa.support;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;

/** Un navegador nuevo por test, para que los tests sean independientes entre sí. */
@ExtendWith(ScreenshotOnFailure.class)
public abstract class BaseTest {

    public static final String BASE_URL =
            System.getProperty("baseUrl", "https://the-internet.herokuapp.com");

    protected WebDriver driver;

    @BeforeEach
    void startBrowser() {
        driver = DriverFactory.create();
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) driver.quit();
    }
}
