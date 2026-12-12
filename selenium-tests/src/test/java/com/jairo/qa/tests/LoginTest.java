package com.jairo.qa.tests;

import com.jairo.qa.pages.LoginPage;
import com.jairo.qa.support.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/** Cada método empieza por su ID de caso (tcNN) para enlazarlo con Jira y la matriz de trazabilidad. */
@Epic("UI · Selenium")
@Owner("Jairo Sierra")
@Feature("Login")
@DisplayName("Login")
class LoginTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("TC-SEL-01 · Login correcto lleva al área segura")
    @TmsLink("QA-4")
    @Severity(SeverityLevel.BLOCKER)
    void tc01_validLoginOpensSecureArea() {
        LoginPage page = new LoginPage(driver).open().loginAs("tomsmith", "SuperSecretPassword!");

        assertThat(page.isInSecureArea()).isTrue();
        assertThat(page.flashMessage()).contains("You logged into a secure area!");
    }

    @ParameterizedTest(name = "usuario=''{0}'' → {2}")
    @DisplayName("TC-SEL-02 · Login con credenciales inválidas muestra error")
    @CsvSource({
            "tomsmith,  wrongPassword,          Your password is invalid!",
            "noexiste,  SuperSecretPassword!,   Your username is invalid!",
            "'',        '',                     Your username is invalid!"
    })
    @TmsLink("QA-5")
    @Severity(SeverityLevel.CRITICAL)
    void tc02_invalidLoginShowsError(String user, String password, String expectedError) {
        LoginPage page = new LoginPage(driver).open().loginAs(user, password);

        assertThat(driver.getCurrentUrl()).endsWith("/login");
        assertThat(page.flashMessage()).contains(expectedError);
    }

    @Test
    @DisplayName("TC-SEL-03 · Logout vuelve al login y cierra la sesión")
    @TmsLink("QA-6")
    @Severity(SeverityLevel.CRITICAL)
    void tc03_logoutEndsSession() {
        LoginPage page = new LoginPage(driver).open()
                .loginAs("tomsmith", "SuperSecretPassword!")
                .logout();

        assertThat(page.flashMessage()).contains("You logged out of the secure area!");

        driver.get(BASE_URL + "/secure");
        assertThat(driver.getCurrentUrl()).endsWith("/login");
        assertThat(page.flashMessage()).contains("You must login to view the secure area!");
    }
}
