package com.jairo.qa.serenity.questions;

import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Question;

public final class LastResponse {

    private LastResponse() {}

    public static Question<Integer> status() {
        return Question.about("el código de la última respuesta")
                .answeredBy(actor -> SerenityRest.lastResponse().statusCode());
    }
}
