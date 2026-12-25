package com.jairo.qa.serenity.support;

import net.serenitybdd.core.Serenity;
import net.serenitybdd.rest.SerenityRest;

/**
 * El hotel público responde a veces con un error 5xx. Aquí se repiten las peticiones que solo preparan
 * el escenario (iniciar sesión y crear habitaciones). Lo que un escenario comprueba no se reintenta.
 */
public final class UnstableHotel {

    private static final int MAX_ATTEMPTS = 5;
    private static final int PAUSE_MS = Integer.getInteger("hotel.retry.pause", 2_000);

    private UnstableHotel() {}

    public static void prepare(String step, Runnable request) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            request.run();
            int status = SerenityRest.lastResponse().statusCode();
            if (status < 500) return;
            leaveRecord("%s: el hotel devolvió %d (intento %d de %d)".formatted(step, status, attempt, MAX_ATTEMPTS));
            if (attempt < MAX_ATTEMPTS) pause(attempt * PAUSE_MS);   // 2, 4, 6 y 8 segundos
        }
    }

    /** El fallo queda en el informe de Serenity y como aviso en GitHub Actions: se tolera, no se oculta. */
    private static void leaveRecord(String notice) {
        Serenity.recordReportData().withTitle(notice).andContents(SerenityRest.lastResponse().asString());
        System.out.println("::warning title=Entorno inestable::" + notice);
    }

    private static void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
