package com.jairo.qa.bdd.support;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class Hooks {

    private final Browser browser;

    public Hooks(Browser browser) {
        this.browser = browser;
    }

    @Before
    public void labelReport() {
        Allure.epic("BDD · Cucumber");
        Allure.label("owner", "Jairo Sierra");
    }

    /** Adjunta una captura al reporte si el escenario falla y cierra siempre el navegador. */
    @After
    public void closeBrowser(Scenario scenario) {
        try {
            if (scenario.isFailed() && browser.isOpen()) {
                byte[] png = ((TakesScreenshot) browser.driver()).getScreenshotAs(OutputType.BYTES);
                scenario.attach(png, "image/png", "Captura al fallar");
            }
        } finally {
            browser.close();
        }
    }
}
