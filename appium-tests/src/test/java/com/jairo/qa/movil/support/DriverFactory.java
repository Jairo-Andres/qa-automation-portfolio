package com.jairo.qa.movil.support;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;

/** Sesión de Appium. Se ajusta con -Dappium.url=... y -Dapp=ruta/al/archivo.apk */
final class DriverFactory {

    private static final String SERVER = System.getProperty("appium.url", "http://127.0.0.1:4723");
    private static final String APP = System.getProperty("app", "../mobile-tests/.cache/mda-2.3.0-27.apk");
    static final String APP_ID = "com.saucelabs.mydemoapp.android";

    private DriverFactory() {}

    static AndroidDriver create() {
        UiAutomator2Options options = new UiAutomator2Options()
                .setApp(Path.of(APP).toAbsolutePath().normalize().toString())
                .setAppPackage(APP_ID)
                .setAppWaitActivity("*")            // la app abre primero una pantalla de presentación
                .setFullReset(false)
                .setNoReset(false)                  // borra los datos de la app en cada sesión
                .setAutoGrantPermissions(true)
                .setUiautomator2ServerInstallTimeout(Duration.ofSeconds(120))
                .setAdbExecTimeout(Duration.ofSeconds(120));
        try {
            return new AndroidDriver(URI.create(SERVER).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("URL de Appium no válida: " + SERVER, e);
        }
    }
}
