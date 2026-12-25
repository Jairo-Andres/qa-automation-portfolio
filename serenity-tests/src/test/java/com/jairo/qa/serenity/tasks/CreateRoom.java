package com.jairo.qa.serenity.tasks;

import com.jairo.qa.serenity.support.TestData;
import net.serenitybdd.core.Serenity;
import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Post;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prepara una habitación por API. El hotel público devuelve a veces un 500 al darla de alta, así que
 * se reintenta. Solo ante un 500 y solo aquí, porque es preparación: lo que se comprueba no se reintenta.
 */
public class CreateRoom implements Task {

    private static final int MAX_ATTEMPTS = 4;
    private static final int PAUSE_MS = 2_000;

    private final String type;
    private final int price;

    public CreateRoom(String type, int price) {
        this.type = type;
        this.price = price;
    }

    public static CreateRoom ofType(String type, int price) {
        return Tasks.instrumented(CreateRoom.class, type, price);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        String token = actor.recall(SignInByApi.TOKEN);
        Map<String, Object> room = Map.of(
                "roomName", TestData.uniqueRoomName(),
                "type", type,
                "accessible", true,
                "description", "Habitación creada por una prueba automatizada",
                "image", "/images/room1.jpg",
                "roomPrice", price,
                "features", List.of("WiFi"));
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            actor.attemptsTo(Post.to("/api/room").with(request -> request
                    .contentType("application/json").cookie(SignInByApi.TOKEN, token).body(room)));
            if (SerenityRest.lastResponse().statusCode() != 500) break;
            leaveRecord(attempt);
            if (attempt < MAX_ATTEMPTS) pause();
        }
        assertThat(SerenityRest.lastResponse().statusCode()).as("alta de la habitación").isEqualTo(201);
        TestData.rememberRoom(SerenityRest.lastResponse().jsonPath().getInt("roomid"));
    }

    /** El fallo queda en el informe de Serenity y como aviso en GitHub Actions: se tolera, no se oculta. */
    private static void leaveRecord(int attempt) {
        String notice = "El hotel devolvió 500 al crear la habitación (intento %d de %d)".formatted(attempt, MAX_ATTEMPTS);
        Serenity.recordReportData().withTitle(notice).andContents(SerenityRest.lastResponse().asString());
        System.out.println("::warning title=Entorno inestable::" + notice);
    }

    private static void pause() {
        try {
            Thread.sleep(PAUSE_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
