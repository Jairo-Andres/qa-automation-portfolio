package com.jairo.qa.movil.tests;

import com.jairo.qa.movil.screens.LoginScreen;
import com.jairo.qa.movil.support.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Móvil · Appium")
@Owner("Jairo Sierra")
@Feature("Login")
@DisplayName("Login móvil")
class LoginTest extends BaseTest {

    @Test
    @DisplayName("TC-APP-01 · Un usuario válido inicia sesión")
    @Severity(SeverityLevel.BLOCKER)
    void tcApp01_validLogin() {
        catalog.openLogin().login("bod@example.com", "10203040");

        catalog.waitUntilLoaded();
        assertThat(catalog.isLoggedIn()).as("el menú ofrece cerrar sesión").isTrue();
    }

    @Test
    @DisplayName("TC-APP-02 · Un usuario bloqueado no puede entrar")
    @Severity(SeverityLevel.CRITICAL)
    void tcApp02_lockedUser() {
        LoginScreen login = catalog.openLogin();
        login.login("alice@example.com", "10203040");

        assertThat(login.showsMessage("Sorry this user has been locked out.")).isTrue();
    }
}
