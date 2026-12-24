package com.jairo.qa.serenity.tasks;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Post;

import java.util.Map;

public class BookRoom implements Task {

    private final int roomId;
    private final String checkin;
    private final String checkout;

    public BookRoom(int roomId, String checkin, String checkout) {
        this.roomId = roomId;
        this.checkin = checkin;
        this.checkout = checkout;
    }

    public static BookRoom number(int roomId, String checkin, String checkout) {
        return Tasks.instrumented(BookRoom.class, roomId, checkin, checkout);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(Post.to("/api/booking").with(request -> request
                .contentType("application/json")
                .body(Map.of(
                        "roomid", roomId,
                        "firstname", actor.getName(),
                        "lastname", "Prueba",
                        "depositpaid", true,
                        "email", "huesped@example.com",
                        "phone", "01234567890",
                        "bookingdates", Map.of("checkin", checkin, "checkout", checkout)))));
    }
}
