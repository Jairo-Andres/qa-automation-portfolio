package com.jairo.qa.serenity.tasks;

import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.actions.Evaluate;

/** La web anima el desplazamiento: Chrome llegaba a pulsar el botón mientras la página aún se movía. */
public final class DisableAnimations {

    private DisableAnimations() {}

    public static Performable onScroll() {
        return Evaluate.javascript("document.documentElement.style.scrollBehavior = 'auto'");
    }
}
