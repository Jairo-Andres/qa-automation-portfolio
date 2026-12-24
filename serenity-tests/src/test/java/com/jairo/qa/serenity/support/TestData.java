package com.jairo.qa.serenity.support;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import net.serenitybdd.core.Serenity;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Datos creados durante un escenario. El hotel es un entorno compartido:
 * se usan valores únicos y al terminar se borra todo lo creado.
 */
public final class TestData {

    private static final String ROOM = "habitación creada";
    private static final String SUBJECT = "asunto enviado";

    private TestData() {}

    public static String uniqueRoomName() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(1_000, 1_000_000));
    }

    public static String uniqueSubject() {
        String subject = "Consulta " + ThreadLocalRandom.current().nextInt(100_000, 1_000_000);
        Serenity.setSessionVariable(SUBJECT).to(subject);
        return subject;
    }

    public static String subject() {
        return Serenity.sessionVariableCalled(SUBJECT);
    }

    public static void rememberRoom(int id) {
        Serenity.setSessionVariable(ROOM).to(id);
    }

    public static int room() {
        return Serenity.<Integer>sessionVariableCalled(ROOM);
    }

    /** Usa RestAssured directamente para que la limpieza no aparezca como un paso del escenario. */
    static void cleanUp() {
        Integer room = Serenity.sessionVariableCalled(ROOM);
        String subject = Serenity.sessionVariableCalled(SUBJECT);
        if (room == null && subject == null) return;

        String token = RestAssured.given().contentType(ContentType.JSON)
                .body(Map.of("username", Hotel.ADMIN_USER, "password", Hotel.ADMIN_PASSWORD))
                .post(Hotel.URL + "/api/auth/login").getCookie("token");
        if (room != null) {
            RestAssured.given().cookie("token", token).delete(Hotel.URL + "/api/room/" + room);
        }
        if (subject != null) {
            List<Integer> ids = RestAssured.given().cookie("token", token).get(Hotel.URL + "/api/message")
                    .jsonPath().getList("messages.findAll { it.subject == '" + subject + "' }.id", Integer.class);
            ids.forEach(id -> RestAssured.given().cookie("token", token).delete(Hotel.URL + "/api/message/" + id));
        }
    }
}
