package com.jairo.qa.movil.support;

import com.jairo.qa.movil.screens.CatalogScreen;
import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

/** Una sesión nueva por test, con los datos de la app borrados. */
@ExtendWith(ScreenshotOnFailure.class)
public abstract class BaseTest {

    protected AndroidDriver driver;
    protected CatalogScreen catalog;

    @BeforeEach
    void startApp() {
        driver = DriverFactory.create();
        catalog = new CatalogScreen(driver).waitUntilLoaded();
    }

    @AfterEach
    void closeApp() {
        if (driver != null) driver.quit();
    }
}
