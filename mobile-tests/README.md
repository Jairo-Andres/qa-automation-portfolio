# Pruebas móviles con Maestro

Pruebas de extremo a extremo de una app Android nativa: [My Demo App](https://github.com/saucelabs/my-demo-app-android) 2.3.0, de Sauce Labs. Es la versión móvil de la misma tienda que se prueba en la web.

```yaml
- tapOn:
    id: "plusIV"
- assertVisible:
    id: "totalPriceTV"
    text: "\\$ 59.98"
```

## Flujos

| Flujo | Qué valida |
|---|---|
| [TC-MOB-01](maestro/flows/tc_mob_01_login.yaml) `smoke` | Login correcto |
| [TC-MOB-02](maestro/flows/tc_mob_02_usuario_bloqueado.yaml) | Usuario bloqueado |
| [TC-MOB-03](maestro/flows/tc_mob_03_login_obligatorios.yaml) | Usuario y contraseña obligatorios |
| [TC-MOB-04](maestro/flows/tc_mob_04_logout.yaml) | Cierre de sesión con confirmación |
| [TC-MOB-05](maestro/flows/tc_mob_05_carrito_total.yaml) | Total según la cantidad |
| [TC-MOB-06](maestro/flows/tc_mob_06_carrito_vacio.yaml) | Vaciar el carrito |
| [TC-MOB-07](maestro/flows/tc_mob_07_ordenar_precio.yaml) | Ordenar por precio |
| [TC-MOB-08](maestro/flows/tc_mob_08_compra_completa.yaml) `smoke` | Compra completa con envío |
| [TC-MOB-09](maestro/flows/tc_mob_09_envio_obligatorios.yaml) | Datos de envío obligatorios |
| [TC-MOB-10 a 14](maestro/known-bugs/) `known-bug` | Bugs conocidos (BUG-12 a 16) |

## Ejecución

Requisitos: [Maestro CLI](https://docs.maestro.dev/maestro-cli/how-to-install-maestro-cli), Java 17+, `adb` y un emulador o móvil Android conectado.

```bash
mobile-tests/run.sh               # descarga la app, la instala y ejecuta los flujos
mobile-tests/run.sh known-bugs    # solo los bugs conocidos (fallan)
maestro test mobile-tests/maestro/flows --include-tags=smoke   # con la app ya instalada
```

En GitHub Actions se usa un emulador con Android 11 (API 30) y aceleración KVM. Antes de arrancarlo se valida la sintaxis de todos los flujos con `maestro check-syntax`.

El reporte JUnit, las capturas y los registros quedan en `reports/maestro/`.

## Organización

```
mobile-tests/
├── download_app.sh   # descarga la app y comprueba su SHA-256 (también la usa Appium)
├── run.sh            # instala la app y lanza la suite (igual en local y en CI)
└── maestro/
    ├── flows/        # un archivo por caso de prueba
    ├── known-bugs/   # fallan mientras el bug exista
    └── common/       # subflujos reutilizables: abrir app, login, añadir producto…
```

- **Flujos independientes:** cada uno borra los datos de la app al empezar.
- **App fijada:** `download_app.sh` comprueba el SHA-256 del APK, así que un cambio en la app no altera los resultados sin avisar.
- **Selectores por `id`:** son más estables que los textos.
