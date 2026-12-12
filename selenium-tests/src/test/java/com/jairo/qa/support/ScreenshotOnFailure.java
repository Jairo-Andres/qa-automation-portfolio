package com.jairo.qa.support;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Si un test falla, guarda una captura en target/screenshots y la adjunta al reporte de Allure.
 * Se ejecuta justo después del test y antes de @AfterEach, cuando el navegador sigue abierto.
 */
public class ScreenshotOnFailure implements AfterTestExecutionCallback {

    @Override
    public void afterTestExecution(ExtensionContext context) {
        if (context.getExecutionException().isEmpty()) return;
        context.getTestInstance()
                .filter(BaseTest.class::isInstance)
                .map(t -> ((BaseTest) t).driver)
                .ifPresent(driver -> {
                    try {
                        Path dir = Path.of("target", "screenshots");
                        Files.createDirectories(dir);
                        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                        Allure.getLifecycle().addAttachment("Captura al fallar", "image/png", "png", png);
                        String name = context.getRequiredTestClass().getSimpleName() + "_"
                                + context.getRequiredTestMethod().getName() + ".png";
                        Files.write(dir.resolve(name), png);
                    } catch (Exception e) {
                        System.err.println("No se pudo guardar la captura: " + e.getMessage());
                    }
                });
    }
}
