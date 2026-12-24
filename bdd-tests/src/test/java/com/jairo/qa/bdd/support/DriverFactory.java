package com.jairo.qa.bdd.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Map;

/** Mismas opciones que selenium-tests: -Dbrowser=chrome|firefox y -Dheadless=true|false. */
final class DriverFactory {

    private DriverFactory() {}

    static WebDriver create() {
        String browser = System.getProperty("browser", "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));

        return switch (browser) {
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) options.addArguments("-headless");
                yield new FirefoxDriver(options);
            }
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) options.addArguments("--headless=new");
                options.addArguments("--window-size=1366,900");
                // La contraseña pública de saucedemo aparece en filtraciones: sin esto, Chrome muestra un aviso que tapa la página
                options.addArguments("--disable-features=PasswordLeakDetection,PasswordManagerOnboarding");
                options.setExperimentalOption("prefs", Map.of(
                        "credentials_enable_service", false,
                        "profile.password_manager_enabled", false,
                        "profile.password_manager_leak_detection", false));
                yield new ChromeDriver(options);
            }
            default -> throw new IllegalArgumentException("Navegador no soportado: " + browser);
        };
    }
}
