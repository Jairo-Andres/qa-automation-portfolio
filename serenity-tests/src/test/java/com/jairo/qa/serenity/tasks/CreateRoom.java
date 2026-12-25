package com.jairo.qa.serenity.tasks;

import com.jairo.qa.serenity.support.TestData;
import com.jairo.qa.serenity.support.UnstableHotel;
import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Post;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateRoom implements Task {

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
        UnstableHotel.prepare("Alta de la habitación", () -> actor.attemptsTo(
                Post.to("/api/room").with(request -> request
                        .contentType("application/json").cookie(SignInByApi.TOKEN, token).body(room))));
        assertThat(SerenityRest.lastResponse().statusCode()).as("alta de la habitación").isEqualTo(201);
        TestData.rememberRoom(SerenityRest.lastResponse().jsonPath().getInt("roomid"));
    }
}
