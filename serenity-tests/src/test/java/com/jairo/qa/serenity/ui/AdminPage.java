package com.jairo.qa.serenity.ui;

import net.serenitybdd.screenplay.targets.Target;

/** Panel de recepción. */
public final class AdminPage {

    public static final Target USERNAME = Target.the("usuario").locatedBy("#username");
    public static final Target PASSWORD = Target.the("contraseña").locatedBy("#password");
    public static final Target LOGIN = Target.the("botón de entrar").locatedBy("#doLogin");
    public static final Target MESSAGES_LINK = Target.the("sección de mensajes").locatedBy("//nav//a[contains(.,'Messages')]");
    public static final Target MESSAGE = Target.the("mensaje «{0}»")
            .locatedBy("//div[contains(@class,'messages')]//p[text()='{0}']");

    private AdminPage() {}
}
