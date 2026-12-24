package com.jairo.qa.serenity.tasks;

import com.jairo.qa.serenity.support.Hotel;
import com.jairo.qa.serenity.ui.AdminPage;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.actions.Enter;
import net.serenitybdd.screenplay.actions.Open;

import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isClickable;

public final class OpenMessages {

    private OpenMessages() {}

    public static Performable inThePanel() {
        return Task.where("{0} entra en el panel y abre los mensajes",
                Open.url(Hotel.URL + "/admin"),
                Wait.until(AdminPage.LOGIN, isClickable()),
                Enter.theValue(Hotel.ADMIN_USER).into(AdminPage.USERNAME),
                Enter.theValue(Hotel.ADMIN_PASSWORD).into(AdminPage.PASSWORD),
                Click.on(AdminPage.LOGIN),
                Wait.until(AdminPage.MESSAGES_LINK, isClickable()),
                Click.on(AdminPage.MESSAGES_LINK));
    }
}
