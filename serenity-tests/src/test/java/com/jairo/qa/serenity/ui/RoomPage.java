package com.jairo.qa.serenity.ui;

import net.serenitybdd.screenplay.targets.Target;

/** Página de una habitación, con su precio y el formulario de reserva. */
public final class RoomPage {

    public static final Target TITLE = Target.the("título de la habitación").locatedBy("//h1");
    public static final Target PRICE = Target.the("precio por noche")
            .locatedBy("//h2[normalize-space()='Book This Room']/following::span[1]");

    public static final Target TOTAL = Target.the("total").locatedBy("//span[normalize-space()='Total']/following-sibling::span");
    public static final Target START_BOOKING = Target.the("botón para elegir las fechas").locatedBy("#doReservation");
    public static final Target FIRST_NAME = Target.the("nombre").locatedBy("//input[@name='firstname']");
    public static final Target LAST_NAME = Target.the("apellido").locatedBy("//input[@name='lastname']");
    public static final Target EMAIL = Target.the("correo").locatedBy("//input[@name='email']");
    public static final Target PHONE = Target.the("teléfono").locatedBy("//input[@name='phone']");
    public static final Target RESERVE = Target.the("botón de reservar").locatedBy("//button[normalize-space()='Reserve Now']");
    public static final Target ERRORS = Target.the("avisos").locatedBy(".booking-card .alert-danger");

    private RoomPage() {}
}
