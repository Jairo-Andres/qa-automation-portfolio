package com.jairo.qa.serenity.tasks;

import com.jairo.qa.serenity.support.Hotel;
import com.jairo.qa.serenity.ui.HotelPage;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Evaluate;
import net.serenitybdd.screenplay.actions.Open;

import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isVisible;

public final class VisitHotel {

    // La web anima el desplazamiento: Chrome llegaba a pulsar el botón mientras la página aún se movía
    private static final String DISABLE_SCROLL_ANIMATION =
            "document.documentElement.style.scrollBehavior = 'auto'";

    private VisitHotel() {}

    public static Performable website() {
        return Task.where("{0} abre la web del hotel",
                Open.url(Hotel.URL),
                Wait.until(HotelPage.FIRST_ROOM, isVisible()),
                Evaluate.javascript(DISABLE_SCROLL_ANIMATION));
    }
}
