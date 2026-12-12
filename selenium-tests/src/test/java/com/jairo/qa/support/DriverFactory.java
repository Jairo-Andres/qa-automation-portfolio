package com.jairo.qa.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Map;

/**
 * Crea el navegador según las propiedades de sistema:
 *   -Dbrowser=chrome|firefox   (por defecto chrome)
 *   -Dheadless=true|false      (por defecto true)
 * Selenium Manager descarga el driver adecuado automáticamente.
 */
public final class DriverFactory {

    private DriverFactory() {}

    public static WebDriver create() {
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
                // Sin gestor de contraseñas: su aviso de "contraseña filtrada" puede bloquear la página tras el login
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
