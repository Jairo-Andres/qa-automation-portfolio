package com.jairo.qa.tests;

import com.jairo.qa.pages.AlertsPage;
import com.jairo.qa.support.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Alertas JavaScript")
class AlertsTest extends BaseTest {

    @Test
    @DisplayName("TC-SEL-05 · Aceptar un alert")
    void tc05_acceptAlert() {
        AlertsPage page = new AlertsPage(driver).open();

        assertThat(page.acceptAlert()).isEqualTo("I am a JS Alert");
        assertThat(page.result()).isEqualTo("You successfully clicked an alert");
    }

    @Test
    @DisplayName("TC-SEL-06 · Cancelar un confirm")
    void tc06_dismissConfirm() {
        AlertsPage page = new AlertsPage(driver).open();
        page.answerConfirm(false);

        assertThat(page.result()).isEqualTo("You clicked: Cancel");
    }

    @Test
    @DisplayName("TC-SEL-07 · Escribir en un prompt")
    void tc07_typeIntoPrompt() {
        AlertsPage page = new AlertsPage(driver).open();
        page.answerPrompt("Selenium");

        assertThat(page.result()).isEqualTo("You entered: Selenium");
    }
}
