# Pruebas móviles con Appium

Login y compra de [My Demo App](https://github.com/saucelabs/my-demo-app-android) para Android, automatizados en **Java con Appium 4 y UiAutomator2**. Es la misma app que se prueba con [Maestro](../mobile-tests/), para poder comparar las dos herramientas.

## Casos

| Caso | Qué valida |
|---|---|
| TC-APP-01 | Login correcto |
| TC-APP-02 | Usuario bloqueado |
| TC-APP-03 | Varias unidades desde la ficha del producto: contador y total |
| TC-APP-04 | El carrito se conserva al pasar la app a segundo plano |
| TC-APP-05 | Compra completa con gastos de envío |

## Appium y Maestro sobre la misma app

| | Maestro | Appium |
|---|---|---|
| Lenguaje | YAML | Java (o casi cualquier otro) |
| Esperas | Automáticas | Explícitas, en `BaseScreen` |
| Infraestructura | Un ejecutable | Servidor, driver y cliente |
| Lógica y datos | Limitados | Los del lenguaje: Page Objects, JUnit, Allure con pasos |
| Dónde se usa aquí | Recorridos completos y bugs conocidos | Casos que se apoyan en código o controlan el dispositivo |

## Ejecución

Requisitos: Java 17+, Maven, Node.js, `adb` y un emulador o móvil Android conectado.

```bash
npm install -g appium@4.1.0
```
```bash
appium driver install uiautomator2@10.12.0
```
```bash
appium-tests/run.sh
```

`run.sh` descarga la app, arranca el servidor de Appium, ejecuta los tests y lo detiene. Los argumentos se pasan a Maven: `appium-tests/run.sh -Dtest=LoginTest`.

## Organización

```
appium-tests/src/test/java/com/jairo/qa/movil/
├── screens/   # Page Objects: una clase por pantalla
├── support/   # sesión de Appium y captura al fallar
└── tests/     # casos de prueba
```
