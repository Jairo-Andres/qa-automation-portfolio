package com.jairo.qa.serenity.support;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.ParameterType;
import io.qameta.allure.Allure;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actors.OnlineCast;
import net.serenitybdd.screenplay.rest.abilities.CallAnApi;

public class Hooks {

    /** Cada actor tiene su propio navegador, que solo se abre si lo usa. */
    @Before(order = 1)
    public void setTheStage() {
        OnStage.setTheStage(new OnlineCast());
        Allure.epic("Screenplay · Serenity");
        Allure.label("owner", "Jairo Sierra");
    }

    @After
    public void cleanUp() {
        TestData.cleanUp();
    }

    /** Los personajes de los escenarios: todos pueden usar la web y la API. */
    @ParameterType("Ana|Marta|Luis")
    public Actor actor(String name) {
        return OnStage.theActorCalled(name).whoCan(CallAnApi.at(Hotel.URL));
    }
}
