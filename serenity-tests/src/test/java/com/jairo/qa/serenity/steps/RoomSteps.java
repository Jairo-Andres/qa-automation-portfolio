package com.jairo.qa.serenity.steps;

import com.jairo.qa.serenity.questions.LastResponse;
import com.jairo.qa.serenity.support.TestData;
import com.jairo.qa.serenity.tasks.BookRoom;
import com.jairo.qa.serenity.tasks.CreateRoom;
import com.jairo.qa.serenity.tasks.OpenRoom;
import com.jairo.qa.serenity.tasks.SignInByApi;
import com.jairo.qa.serenity.tasks.Wait;
import com.jairo.qa.serenity.ui.RoomPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.Actor;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static net.serenitybdd.screenplay.actors.OnStage.theActorInTheSpotlight;
import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.containsText;
import static org.hamcrest.Matchers.is;

public class RoomSteps {

    @Dado("que {actor}, de recepción, ha creado una habitación {string} de {int} libras")
    public void createsRoom(Actor actor, String type, int price) {
        actor.attemptsTo(SignInByApi.asReceptionist(), CreateRoom.ofType(type, price));
    }

    @Cuando("{actor} abre la página de esa habitación")
    public void opensRoom(Actor actor) {
        actor.attemptsTo(OpenRoom.number(TestData.room()));
    }

    @Entonces("ve una {string} a {int} libras por noche")
    public void seesRoom(String type, int price) {
        theActorInTheSpotlight().attemptsTo(
                Wait.until(RoomPage.TITLE, containsText(type)),
                Wait.until(RoomPage.PRICE, containsText("£" + price)));
    }

    @Dado("{actor} la ha reservado del {string} al {string}")
    public void hasBooked(Actor actor, String checkin, String checkout) {
        actor.attemptsTo(BookRoom.number(TestData.room(), checkin, checkout));
        actor.should(seeThat(LastResponse.status(), is(201)));
    }

    @Cuando("{actor} intenta reservarla del {string} al {string}")
    public void triesToBook(Actor actor, String checkin, String checkout) {
        actor.attemptsTo(BookRoom.number(TestData.room(), checkin, checkout));
    }

    @Entonces("su reserva se rechaza por conflicto de fechas")
    public void bookingRejected() {
        theActorInTheSpotlight().should(seeThat(LastResponse.status(), is(409)));
    }
}
