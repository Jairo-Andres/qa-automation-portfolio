package com.jairo.qa.serenity.tasks;

import com.jairo.qa.serenity.ui.HotelPage;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.actions.Enter;

public final class SendMessage {

    private SendMessage() {}

    public static Performable withSubject(String subject) {
        return Task.where("{0} envía un mensaje con el asunto «" + subject + "»",
                Enter.theValue("Ana García").into(HotelPage.NAME),
                Enter.theValue("ana@example.com").into(HotelPage.EMAIL),
                Enter.theValue("01234567890").into(HotelPage.PHONE),
                Enter.theValue(subject).into(HotelPage.SUBJECT),
                Enter.theValue("¿Se puede dejar el equipaje antes de la hora de entrada?").into(HotelPage.MESSAGE),
                Click.on(HotelPage.SUBMIT));
    }
}
