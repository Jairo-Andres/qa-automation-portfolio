package com.jairo.qa.api;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Issue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Comportamiento ESPERADO según la semántica HTTP; hoy falla por los bugs de docs/BUGS.md.
 * Excluidos de la ejecución normal: mvn test -Pknown-bugs
 */
@Tag("known-bug")
@Epic("API · REST Assured")
@Owner("Jairo Sierra")
@Feature("Bugs conocidos")
@DisplayName("Bugs conocidos de la API")
class KnownApiBugsTest extends BaseApiTest {

    @Test
    @Issue("QA-16")
    @DisplayName("TC-API-12 · Crear con datos incompletos devuelve 400 (BUG-01)")
    @Severity(SeverityLevel.NORMAL)
    void tc12_incompleteBodyReturns400() {
        given(spec).body(Map.of("firstname", "SoloNombre")).post("/booking")
                .then().statusCode(400);
    }

    @Test
    @Issue("QA-17")
    @DisplayName("TC-API-13 · Borrar devuelve 200 o 204 (BUG-02)")
    @Severity(SeverityLevel.MINOR)
    void tc13_deleteReturns200or204() {
        int id = createBooking(Booking.random());

        given(spec).cookie("token", token()).delete("/booking/{id}", id)
                .then().statusCode(anyOf(is(200), is(204)));
    }

    @Test
    @Issue("QA-18")
    @DisplayName("TC-API-14 · Credenciales incorrectas devuelven 401 (BUG-03)")
    @Severity(SeverityLevel.MINOR)
    void tc14_badCredentialsReturn401() {
        given(spec).body(Map.of("username", "admin", "password", "incorrecta")).post("/auth")
                .then().statusCode(401);
    }
}
