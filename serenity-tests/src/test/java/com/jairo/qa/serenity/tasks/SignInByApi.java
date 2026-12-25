package com.jairo.qa.serenity.tasks;

import com.jairo.qa.serenity.support.Hotel;
import com.jairo.qa.serenity.support.UnstableHotel;
import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Post;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Inicia sesión por API y recuerda el token, que el servidor devuelve en una cookie. */
public class SignInByApi implements Task {

    public static final String TOKEN = "token";

    public static SignInByApi asReceptionist() {
        return Tasks.instrumented(SignInByApi.class);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        UnstableHotel.prepare("Inicio de sesión", () -> actor.attemptsTo(
                Post.to("/api/auth/login").with(request -> request
                        .contentType("application/json")
                        .body(Map.of("username", Hotel.ADMIN_USER, "password", Hotel.ADMIN_PASSWORD)))));
        assertThat(SerenityRest.lastResponse().statusCode()).as("inicio de sesión por API").isEqualTo(200);
        actor.remember(TOKEN, SerenityRest.lastResponse().getCookie(TOKEN));
    }
}
