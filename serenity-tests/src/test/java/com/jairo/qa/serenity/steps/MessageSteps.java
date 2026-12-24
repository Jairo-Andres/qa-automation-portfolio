package com.jairo.qa.serenity.steps;

import com.jairo.qa.serenity.questions.LastResponse;
import com.jairo.qa.serenity.support.TestData;
import com.jairo.qa.serenity.tasks.OpenMessages;
import com.jairo.qa.serenity.tasks.SendMessage;
import com.jairo.qa.serenity.tasks.VisitHotel;
import com.jairo.qa.serenity.tasks.Wait;
import com.jairo.qa.serenity.ui.AdminPage;
import com.jairo.qa.serenity.ui.HotelPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.rest.interactions.Get;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static net.serenitybdd.screenplay.actors.OnStage.theActorInTheSpotlight;
import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.containsText;
import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isVisible;
import static org.hamcrest.Matchers.is;

public class MessageSteps {

    @Dado("(que ){actor} visita la web del hotel")
    public void visitsWebsite(Actor actor) {
        actor.attemptsTo(VisitHotel.website());
    }

    @Cuando("envía un mensaje de contacto")
    public void sendsMessage() {
        sendsMessageWithSubject(TestData.uniqueSubject());
    }

    @Cuando("envía un mensaje con el asunto {string}")
    public void sendsMessageWithSubject(String subject) {
        theActorInTheSpotlight().attemptsTo(SendMessage.withSubject(subject));
    }

    @Entonces("la web le confirma que se ha enviado")
    public void seesConfirmation() {
        theActorInTheSpotlight().attemptsTo(
                Wait.until(HotelPage.CONFIRMATION, containsText("Thanks for getting in touch Ana García!")));
    }

    @Entonces("la web le avisa de que {string}")
    public void seesWarning(String warning) {
        theActorInTheSpotlight().attemptsTo(Wait.until(HotelPage.ERRORS, containsText(warning)));
    }

    @Entonces("{actor}, de recepción, lo encuentra en su panel")
    public void findsMessageInPanel(Actor actor) {
        actor.attemptsTo(
                OpenMessages.inThePanel(),
                Wait.until(AdminPage.MESSAGE.of(TestData.subject()), isVisible()));
    }

    @Cuando("{actor} pide la lista de mensajes sin iniciar sesión")
    public void asksForMessages(Actor actor) {
        actor.attemptsTo(Get.resource("/api/message"));
    }

    @Entonces("el hotel le deniega el acceso")
    public void accessDenied() {
        theActorInTheSpotlight().should(seeThat(LastResponse.status(), is(403)));
    }
}
