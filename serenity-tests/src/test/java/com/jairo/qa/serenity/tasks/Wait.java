package com.jairo.qa.serenity.tasks;

import net.serenitybdd.core.pages.WebElementState;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.targets.Target;
import net.serenitybdd.screenplay.waits.WaitUntil;
import org.hamcrest.Matcher;

/** La web carga su contenido después de mostrarse y a veces tarda: la espera por defecto (5 s) se queda corta. */
public final class Wait {

    private static final int SECONDS = 45;

    private Wait() {}

    public static Performable until(Target target, Matcher<WebElementState> condition) {
        return WaitUntil.the(target, condition).forNoMoreThan(SECONDS).seconds();
    }
}
