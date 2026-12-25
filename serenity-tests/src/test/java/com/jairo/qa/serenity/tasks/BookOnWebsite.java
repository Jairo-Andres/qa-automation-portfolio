package com.jairo.qa.serenity.tasks;

import com.jairo.qa.serenity.ui.RoomPage;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.actions.Enter;

import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isVisible;

/** Rellena y envía el formulario de reserva de la habitación que está abierta. */
public final class BookOnWebsite {

    private BookOnWebsite() {}

    public static Performable theOpenRoom() {
        return Task.where("{0} reserva la habitación desde la web",
                Wait.until(RoomPage.START_BOOKING, isVisible()),
                Click.on(RoomPage.START_BOOKING),
                Enter.theValue("Marta").into(RoomPage.FIRST_NAME),
                Enter.theValue("Prueba").into(RoomPage.LAST_NAME),
                Enter.theValue("huesped@example.com").into(RoomPage.EMAIL),
                Enter.theValue("01234567890").into(RoomPage.PHONE),
                Click.on(RoomPage.RESERVE));
    }
}
