package com.jairo.qa.tests;

import com.jairo.qa.pages.UploadPage;
import com.jairo.qa.support.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Subida de archivos")
class UploadTest extends BaseTest {

    @Test
    @DisplayName("TC-SEL-10 · Subir un archivo muestra su nombre")
    void tc10_uploadFile(@TempDir Path tmp) throws IOException {
        Path file = Files.writeString(tmp.resolve("evidencia-qa.txt"), "archivo de prueba");

        UploadPage page = new UploadPage(driver).open().upload(file);

        assertThat(page.title()).isEqualTo("File Uploaded!");
        assertThat(page.uploadedFileName()).isEqualTo("evidencia-qa.txt");
    }
}
