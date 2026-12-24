package com.jairo.qa.serenity.tasks;

import com.jairo.qa.serenity.support.Hotel;
import com.jairo.qa.serenity.ui.RoomPage;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Open;

import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isVisible;

/** Va directamente a la página de la habitación: la portada solo muestra las tres primeras. */
public final class OpenRoom {

    private OpenRoom() {}

    public static Performable number(int roomId) {
        return Task.where("{0} abre la página de la habitación " + roomId,
                Open.url(Hotel.URL + "/reservation/" + roomId + "?checkin=2027-03-10&checkout=2027-03-12"),
                Wait.until(RoomPage.PRICE, isVisible()));
    }
}
