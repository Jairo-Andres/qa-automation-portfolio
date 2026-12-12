package com.jairo.qa.pages;

import com.jairo.qa.support.BaseTest;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ImagesPage extends BasePage {

    private static final By IMAGES = By.cssSelector(".example img");

    public ImagesPage(WebDriver driver) {
        super(driver);
    }

    @Step("Abrir la página de imágenes")
    public ImagesPage open() {
        driver.get(BaseTest.BASE_URL + "/broken_images");
        return this;
    }

    /** Devuelve el src de cada imagen que el navegador no pudo cargar (naturalWidth == 0). */
    @Step("Buscar imágenes que no cargaron")
    public List<String> brokenImages() {
        visible(IMAGES);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        return driver.findElements(IMAGES).stream()
                .filter(img -> ((Number) js.executeScript(
                        "return arguments[0].complete ? arguments[0].naturalWidth : -1;", img)).intValue() == 0)
                .map(img -> img.getAttribute("src"))
                .toList();
    }
}
