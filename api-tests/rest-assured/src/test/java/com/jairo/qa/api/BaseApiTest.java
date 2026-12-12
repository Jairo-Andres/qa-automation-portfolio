package com.jairo.qa.api;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

import java.util.Map;

import static io.restassured.RestAssured.given;

public abstract class BaseApiTest {

    protected static RequestSpecification spec;

    @BeforeAll
    static void setUp() {
        spec = new RequestSpecBuilder()
                .setBaseUri(System.getProperty("baseUrl", "https://restful-booker.herokuapp.com"))
                .setContentType(ContentType.JSON)
                .setAccept("application/json")     // con la lista de tipos por defecto la API responde 418
                .addFilter(new AllureRestAssured())      // petición y respuesta adjuntas al reporte
                .build();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected static String token() {
        return given(spec)
                .body(Map.of("username", "admin", "password", "password123"))
                .post("/auth")
                .then().statusCode(200)
                .extract().path("token");
    }

    protected static int createBooking(Booking booking) {
        return given(spec)
                .body(booking)
                .post("/booking")
                .then().statusCode(200)
                .extract().path("bookingid");
    }
}
