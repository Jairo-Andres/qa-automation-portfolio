# Cómo ejecutar las pruebas

[← Volver al README](../README.md)

## Con Docker, sin instalar nada más
```bash
docker compose run --rm sql         # base de datos, con PostgreSQL
docker compose run --rm api         # colección de Postman
docker compose run --rm contract    # contrato con Pact
docker compose run --rm security    # escaneo con OWASP ZAP
docker compose down                 # al terminar
```

Levantan su propia copia de la API y de la base de datos. Las demás suites necesitan un navegador o un emulador y se ejecutan como se explica a continuación.

## Tests de UI
Requisitos: Python 3.10+

```bash
python -m venv .venv
.venv\Scripts\activate          # Windows  (en Linux/Mac: source .venv/bin/activate)
pip install -r requirements.txt
playwright install chromium
pytest
```

Opciones útiles:
```bash
pytest --headed --slowmo 500    # ver el navegador mientras se ejecuta
pytest -m smoke                 # solo los tests críticos
```

Reporte: `reports/ui-report.html`. Si un test falla, en `test-results/` se guardan la captura y la traza, que se puede abrir con `playwright show-trace <archivo.zip>`.

## Tests de Selenium
Requisitos: Java 17+, Maven y Chrome (Selenium Manager descarga el driver solo).

```bash
cd selenium-tests
mvn test                                    # suite normal, headless
mvn test -Dheadless=false -Dbrowser=firefox # ver el navegador / usar Firefox
mvn test -Pknown-bugs                       # solo los tests de bugs conocidos (fallan)
```

Reportes en `selenium-tests/target/surefire-reports/` y capturas de los fallos en `target/screenshots/`.

## Escenarios de Cucumber
Requisitos: Java 17+, Maven y Chrome o Firefox.

```bash
cd bdd-tests
mvn test                                # suite normal, headless
mvn test -Dcucumber.filter.tags=@smoke  # solo los críticos
mvn test -Pknown-bugs                   # solo los bugs conocidos (fallan)
```

Reporte: `bdd-tests/target/cucumber/reporte.html`.

## Flujos móviles con Maestro
Requisitos: [Maestro CLI](https://docs.maestro.dev/maestro-cli/how-to-install-maestro-cli), Java 17+, `adb` y un emulador o móvil Android conectado.

```bash
mobile-tests/run.sh               # instala la app y ejecuta los flujos
mobile-tests/run.sh known-bugs    # solo los bugs conocidos (fallan)
```

## Tests móviles con Appium
Requisitos: Java 17+, Maven, Node.js, `adb` y un emulador o móvil Android conectado.

```bash
npm install -g appium@4.1.0
appium driver install uiautomator2@10.12.0
appium-tests/run.sh
```

## Screenplay con Serenity
```bash
cd serenity-tests
mvn clean verify                  # suite normal
mvn clean verify -Pknown-bugs     # solo los bugs conocidos (fallan)
```

Informe: `serenity-tests/target/site/serenity/index.html`.

## Pruebas de base de datos
```bash
cd database-tests
pip install -r requirements.txt
pytest                      # SQLite en memoria, sin instalar nada más
```

## Pruebas de accesibilidad
Con el entorno de los tests de UI ya instalado, más `npm ci` (instala axe-core):
```bash
pytest -m a11y
```

## Pruebas de rendimiento
Requisito: [k6](https://grafana.com/docs/k6/latest/set-up/install-k6/).
```bash
k6 run performance/k6/load-test.js      # carga
k6 run performance/k6/stress-test.js    # estrés
```
Para el reporte HTML: `K6_WEB_DASHBOARD=true K6_WEB_DASHBOARD_EXPORT=reports/k6-load.html k6 run ...`

## Tests de API con REST Assured
Requisitos: Java 17+ y Maven.

```bash
cd api-tests/rest-assured
mvn test                 # suite normal
mvn test -Pknown-bugs    # los 3 bugs conocidos (fallan)
```

## Reporte de Allure en local
Después de ejecutar los tests de Java (requiere Node.js):
```bash
npx allure-commandline serve selenium-tests/target/allure-results
```

## Tests de API con Postman
Requisitos: Node.js 18+

```bash
npm install
npm run test:api
```

Reporte: `reports/api-report.html`.

También se puede importar la colección y el environment de `api-tests/postman/` en Postman y ejecutarla con el **Collection Runner**.

## Ver los resultados en GitHub Actions

En la pestaña **Actions**, al abrir cualquier ejecución:
- **Summary** muestra una tabla con cada prueba de UI y de API y su resultado (generada por [scripts/test_summary.py](../scripts/test_summary.py) a partir de los reportes JUnit).
- El job **Reporte Allure** publica el reporte combinado (Selenium, REST Assured, Cucumber, Serenity, Maestro, Appium y SQL) en GitHub Pages con historial y tendencias: pasos de cada test, severidad, responsable, ambiente y categorías propias (*bug conocido* frente a *fallo nuevo*, definidas en [allure/categories.json](../allure/categories.json)). Incluye siempre los 18 tests de bugs conocidos, en rojo. Los 5 de Selenium y REST Assured enlazan a su bug en Jira, que se actualiza con los de Selenium solo en la ejecución semanal o manual.
- Al final de esa misma página, en **Artifacts**, se descargan los reportes completos: `ui-report`, `api-report`, `cucumber-report`, `serenity-report`, `maestro-report`, `appium-report` y `security-report`, entre otros.
