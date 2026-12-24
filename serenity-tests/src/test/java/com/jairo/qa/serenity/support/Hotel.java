package com.jairo.qa.serenity.support;

/** Dirección y credenciales de demostración, publicadas por el propio proyecto restful-booker-platform. */
public final class Hotel {

    public static final String URL = System.getProperty("hotel.url", "https://automationintesting.online");
    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASSWORD = "password";

    private Hotel() {}
}
