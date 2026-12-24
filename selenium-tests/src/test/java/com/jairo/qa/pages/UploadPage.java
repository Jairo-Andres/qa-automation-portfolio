package com.jairo.qa.pages;

import com.jairo.qa.support.BaseTest;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.nio.file.Path;

public class UploadPage extends BasePage {

    private static final By FILE_INPUT = By.id("file-upload");
    private static final By SUBMIT = By.id("file-submit");
    private static final By UPLOADED = By.id("uploaded-files");
    private static final By TITLE = By.tagName("h3");

    public UploadPage(WebDriver driver) {
        super(driver);
    }

    @Step("Abrir la página de subida")
    public UploadPage open() {
        driver.get(BaseTest.BASE_URL + "/upload");
        return this;
    }

    @Step("Adjuntar el archivo y pulsar Upload")
    public UploadPage upload(Path file) {
        // sendKeys sobre el <input type=file> evita abrir el diálogo nativo del sistema
        driver.findElement(FILE_INPUT).sendKeys(file.toAbsolutePath().toString());
        // La página de resultado tiene también un <h3>: sin esta espera se podría leer el de la anterior
        WebElement oldTitle = visible(TITLE);
        click(SUBMIT);
        waitForReload(oldTitle);
        return this;
    }

    public String title() {
        return visible(TITLE).getText();
    }

    public String uploadedFileName() {
        return visible(UPLOADED).getText().trim();
    }
}
