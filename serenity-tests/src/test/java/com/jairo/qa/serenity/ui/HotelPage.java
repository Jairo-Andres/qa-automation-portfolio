package com.jairo.qa.serenity.ui;

import net.serenitybdd.screenplay.targets.Target;

/** Web pública del hotel. */
public final class HotelPage {

    private static final String CONTACT = "#contact ";

    public static final Target NAME = Target.the("nombre").locatedBy(CONTACT + "#name");
    public static final Target EMAIL = Target.the("correo").locatedBy(CONTACT + "#email");
    public static final Target PHONE = Target.the("teléfono").locatedBy(CONTACT + "#phone");
    public static final Target SUBJECT = Target.the("asunto").locatedBy(CONTACT + "#subject");
    public static final Target MESSAGE = Target.the("mensaje").locatedBy(CONTACT + "#description");
    public static final Target SUBMIT = Target.the("botón de enviar").locatedBy(CONTACT + "button");
    public static final Target CONFIRMATION = Target.the("confirmación").locatedBy(CONTACT + "h3");
    public static final Target ERRORS = Target.the("avisos").locatedBy(CONTACT + ".alert-danger");

    /** Las habitaciones son lo último en cargarse y desplazan el resto de la página. */
    public static final Target FIRST_ROOM = Target.the("primera habitación").locatedBy("(//div[contains(@class,'room-card')])[1]");

    private HotelPage() {}
}
