package com.jairo.qa.api;

import java.util.UUID;

/** Cuerpo de una reserva. Jackson lo serializa a JSON. */
public record Booking(String firstname, String lastname, int totalprice, boolean depositpaid,
                      Dates bookingdates, String additionalneeds) {

    public record Dates(String checkin, String checkout) {}

    /** Datos únicos en cada ejecución para que los tests no dependan entre sí. */
    public static Booking random() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return new Booking("QA-" + id, "Automation", 150, true,
                new Dates("2027-01-10", "2027-01-15"), "Breakfast");
    }
}
