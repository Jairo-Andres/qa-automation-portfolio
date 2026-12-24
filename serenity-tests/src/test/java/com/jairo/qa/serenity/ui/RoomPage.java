package com.jairo.qa.serenity.ui;

import net.serenitybdd.screenplay.targets.Target;

/** Página de una habitación, con su precio y el formulario de reserva. */
public final class RoomPage {

    public static final Target TITLE = Target.the("título de la habitación").locatedBy("//h1");
    public static final Target PRICE = Target.the("precio por noche")
            .locatedBy("//h2[normalize-space()='Book This Room']/following::span[1]");

    private RoomPage() {}
}
