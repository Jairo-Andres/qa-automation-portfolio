package com.jairo.qa.api;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

/**
 * Misma API que la colección de Postman, ahora en código Java.
 * Cada test crea sus propios datos, así que se pueden ejecutar en cualquier orden.
 */
@Epic("API · REST Assured")
@Owner("Jairo Sierra")
@Feature("Reservas")
@DisplayName("API de reservas")
class BookingApiTest extends BaseApiTest {

    @Test
    @Tag("smoke")
    @DisplayName("TC-API-01 · Health check responde en menos de 3 s")
    @Severity(SeverityLevel.CRITICAL)
    void tc01_healthCheck() {
        given(spec).get("/ping")
                .then().statusCode(anyOf(is(200), is(201)))      // devuelve 201: ver OBS-01 en BUGS.md
                .time(lessThan(3000L));
    }

    @Test
    @DisplayName("TC-API-02 · Autenticación devuelve un token")
    @Severity(SeverityLevel.BLOCKER)
    void tc02_authReturnsToken() {
        given(spec).body(Map.of("username", "admin", "password", "password123"))
                .post("/auth")
                .then().statusCode(200)
                .body("token", matchesPattern("^[a-z0-9]{10,}$"));
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC-API-03 · Crear una reserva devuelve el id y los mismos datos")
    @Severity(SeverityLevel.BLOCKER)
    void tc03_createBooking() {
        Booking booking = Booking.random();

        given(spec).body(booking).post("/booking")
                .then().statusCode(200)
                .body("bookingid", greaterThan(0))
                .body("booking.firstname", equalTo(booking.firstname()))
                .body("booking.totalprice", equalTo(booking.totalprice()))
                .body("booking.bookingdates.checkin", equalTo(booking.bookingdates().checkin()));
    }

    @Test
    @DisplayName("TC-API-04 · Consultar una reserva cumple el esquema JSON")
    @Severity(SeverityLevel.NORMAL)
    void tc04_getBookingMatchesSchema() {
        Booking booking = Booking.random();
        int id = createBooking(booking);

        given(spec).get("/booking/{id}", id)
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking.json"))
                .body("lastname", equalTo(booking.lastname()));
    }

    @Test
    @DisplayName("TC-API-05 · Buscar por nombre encuentra la reserva creada")
    @Severity(SeverityLevel.NORMAL)
    void tc05_searchByName() {
        Booking booking = Booking.random();
        int id = createBooking(booking);

        given(spec).queryParam("firstname", booking.firstname()).get("/booking")
                .then().statusCode(200)
                .body("bookingid", hasItem(id));
    }

    @Test
    @DisplayName("TC-API-06 · Actualizar (PUT) con token cambia todos los campos")
    @Severity(SeverityLevel.CRITICAL)
    void tc06_updateWithToken() {
        int id = createBooking(Booking.random());
        Booking updated = new Booking("Nuevo", "Nombre", 300, false,
                new Booking.Dates("2027-02-01", "2027-02-03"), "Late checkout");

        given(spec).cookie("token", token()).body(updated).put("/booking/{id}", id)
                .then().statusCode(200)
                .body("firstname", equalTo("Nuevo"))
                .body("totalprice", equalTo(300))
                .body("depositpaid", equalTo(false));
    }

    @Test
    @DisplayName("TC-API-07 · Actualizar parcialmente (PATCH) solo cambia los campos enviados")
    @Severity(SeverityLevel.NORMAL)
    void tc07_partialUpdate() {
        Booking booking = Booking.random();
        int id = createBooking(booking);

        given(spec).cookie("token", token()).body(Map.of("totalprice", 999)).patch("/booking/{id}", id)
                .then().statusCode(200)
                .body("totalprice", equalTo(999))
                .body("firstname", equalTo(booking.firstname()));
    }

    @Test
    @DisplayName("TC-API-08 · Borrar una reserva y comprobar que ya no existe")
    @Severity(SeverityLevel.CRITICAL)
    void tc08_deleteBooking() {
        int id = createBooking(Booking.random());

        given(spec).cookie("token", token()).delete("/booking/{id}", id)
                .then().statusCode(anyOf(is(200), is(201), is(204)));   // devuelve 201: ver BUG-02

        given(spec).get("/booking/{id}", id).then().statusCode(404);
    }

    @Test
    @DisplayName("TC-API-09 · Modificar sin token devuelve 403")
    @Severity(SeverityLevel.CRITICAL)
    void tc09_updateWithoutToken() {
        int id = createBooking(Booking.random());

        given(spec).body(Booking.random()).put("/booking/{id}", id)
                .then().statusCode(403);
    }

    @Test
    @DisplayName("TC-API-10 · Borrar con un token inválido devuelve 403")
    @Severity(SeverityLevel.NORMAL)
    void tc10_deleteWithInvalidToken() {
        int id = createBooking(Booking.random());

        given(spec).cookie("token", "token-invalido").delete("/booking/{id}", id)
                .then().statusCode(403);
    }

    @Test
    @DisplayName("TC-API-11 · Consultar una reserva inexistente devuelve 404")
    @Severity(SeverityLevel.MINOR)
    void tc11_bookingNotFound() {
        given(spec).get("/booking/{id}", 999_999_999).then().statusCode(404);
    }
}
