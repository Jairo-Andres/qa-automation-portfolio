# QA Automation Portfolio

🇬🇧 [Read this in English](README.en.md)

![Tests](https://github.com/Jairo-Andres/qa-automation-portfolio/actions/workflows/tests.yml/badge.svg)

📊 **Reporte de Allure (último run):** https://jairo-andres.github.io/qa-automation-portfolio/

Proyecto de automatización de pruebas **web, móviles, de API y de base de datos**, con pruebas de **rendimiento**, **seguridad** y **accesibilidad**, escenarios **BDD** en español, reporte de Allure y gestión de casos y bugs en Jira:

| Parte | Herramientas | Aplicación bajo prueba |
|---|---|---|
| **UI / E2E** | Python · Playwright · pytest · Page Object Model | [saucedemo.com](https://www.saucedemo.com) (tienda online de demo) |
| **UI / E2E** | Java · Selenium WebDriver · JUnit 5 · AssertJ · Maven · Page Object Model | [the-internet](https://the-internet.herokuapp.com) (app de demo con casos difíciles: alertas, esperas, uploads) |
| **BDD** | Java · Cucumber · Gherkin en español · Selenium WebDriver | saucedemo.com (reglas de negocio) |
| **BDD y Screenplay** | Java · Serenity BDD · Cucumber · web y API en un mismo escenario | [Shady Meadows B&B](https://automationintesting.online) (hotel de práctica) |
| **Móvil** | Maestro · Android (emulador en CI) | [My Demo App](https://github.com/saucelabs/my-demo-app-android) (app nativa de la misma tienda) |
| **Móvil** | Java · Appium · UiAutomator2 · JUnit 5 | My Demo App (misma app, en código) |
| **API REST** | Postman · Newman · JSON Schema | [restful-booker](https://restful-booker.herokuapp.com/apidoc/index.html) (API de reservas de hotel) |
| **API REST** | Java · REST Assured · JSON Schema · JUnit 5 | restful-booker (misma API, en código) |
| **Base de datos** | SQL · Python · pytest · PostgreSQL y SQLite | Base de reservas propia |
| **Contrato** | Pact · Node.js | restful-booker (copia local) |
| **Seguridad** | OWASP ZAP · Docker | restful-booker (copia local) |
| **Pruebas manuales** | [Sesión exploratoria](docs/SESION-EXPLORATORIA.md) con misión, notas y 3 bugs | Shady Meadows B&B |
| **Rendimiento** | k6 (carga y estrés, umbrales que hacen fallar el CI) | restful-booker |
| **Accesibilidad** | axe-core · Playwright (WCAG 2.1 A/AA) | saucedemo.com |

Las suites se ejecutan con **GitHub Actions** en cada push. Los casos de prueba y los bugs se gestionan en **Jira**, y si un test de Selenium falla el pipeline crea (o actualiza) el bug en Jira automáticamente.

---

📋 **[Plan de pruebas](docs/PLAN-DE-PRUEBAS.md):** alcance, riesgos, prioridades, criterios para aprobar una versión y estado actual de cada aplicación.

## Qué se prueba

### UI (15 tests)
- **Login:** acceso correcto y 4 casos negativos (usuario bloqueado, contraseña incorrecta, campos vacíos), usando tests parametrizados.
- **Carrito:** añadir uno o varios productos, verificar el contador y eliminar productos.
- **Checkout:** compra completa end-to-end y validación de campos obligatorios del formulario.
- **Ordenación:** por precio (ascendente y descendente) y por nombre (Z-A).

### Accesibilidad con axe-core (7 tests)
- Auditoría **WCAG 2.1 A/AA** de login, error de login, productos, carrito y checkout: falla si aparece una violación crítica o grave.
- Navegación **solo con teclado** por el formulario de login (WCAG 2.1.1).
- 2 buenas prácticas incumplidas registradas como bugs (BUG-06 y BUG-07), con `xfail(strict=True)`.
- El detalle de cada auditoría queda en `reports/accessibility/*.json`.

### Rendimiento con k6
- Flujo de usuario: crear reserva → consultarla → buscarla por nombre, con *checks* en cada respuesta.
- **Carga** (en cada push): 10 usuarios simultáneos durante 1 minuto. Umbrales: p95 < 800 ms, p99 < 1,5 s, crear reserva p95 < 1 s, menos del 1 % de errores. Si se incumplen, el job falla.
- **Estrés** (semanal o manual): escalones de 10, 20 y 30 usuarios para ver dónde empieza a degradarse la API.
- Reporte HTML del panel de k6 en *Artifacts* y tabla de resultados en el resumen del run.
- La carga es moderada a propósito: restful-booker es un servicio público y gratuito.

### UI con Selenium + Java (13 tests · 12 casos)
- **Login:** acceso correcto, 3 combinaciones inválidas (`@ParameterizedTest`) y logout que bloquea el área segura.
- **Esperas explícitas:** contenido que aparece tras una carga asíncrona (`WebDriverWait`, sin `Thread.sleep`).
- **Alertas JavaScript:** alert, confirm y prompt.
- **Formularios:** checkboxes, lista desplegable (`Select`) y subida de archivos.
- **Bugs conocidos:** 2 tests que hoy fallan por defectos reales de la app (imágenes rotas y una errata intermitente); se ejecutan aparte para no bloquear el pipeline.
- Se ejecuta en **Chrome y Firefox** en paralelo (matriz de GitHub Actions).
- Captura de pantalla automática al fallar (también adjunta en Allure) y navegador configurable (`-Dbrowser=chrome|firefox`, `-Dheadless=false`).

### BDD con Cucumber (8 casos + 4 de bugs conocidos)
- **Resumen del pedido:** subtotal, impuesto del 8 % y total con distintas combinaciones de productos.
- **Carrito:** se conserva al cerrar sesión o cancelar la compra y se vacía al confirmarla.
- **Acceso:** ninguna página interna se abre sin iniciar sesión.
- Escenarios declarativos en español, que se pueden leer sin saber programar.
- Más detalle en [bdd-tests/](bdd-tests/).

### Móvil con Maestro (9 flujos + 5 de bugs conocidos)
- **Login:** acceso correcto, usuario bloqueado, campos obligatorios y cierre de sesión.
- **Carrito y catálogo:** total según la cantidad, vaciado y orden por precio.
- **Compra completa:** de la ficha del producto a la confirmación, con gastos de envío.
- Emulador Android con aceleración KVM en GitHub Actions.
- Más detalle en [mobile-tests/](mobile-tests/).

### Móvil con Appium + Java (5 tests)
- Login, usuario bloqueado, cantidades, compra completa y app en segundo plano.
- Page Objects por pantalla y comparación con Maestro sobre la misma app.
- Más detalle en [appium-tests/](appium-tests/).

### Screenplay con Serenity (4 casos + 4 de bugs conocidos)
- Escenarios que combinan la API y la web, con varios usuarios a la vez.
- Mensajes de los huéspedes, habitaciones nuevas y reservas que se solapan.
- Datos únicos por escenario, que se borran al terminar.
- Más detalle en [serenity-tests/](serenity-tests/).

### Base de datos con SQL (13 casos · 40 pruebas)
- **Integridad:** restricciones, claves foráneas, reservas que no se solapan y transacciones.
- **Consultas de negocio:** `JOIN`, agregaciones y funciones de ventana, con resultados calculados a mano.
- **Auditoría de datos:** encuentra duplicados, registros huérfanos, solapes y cobros de más en datos importados.
- Las mismas pruebas en PostgreSQL y SQLite.
- Más detalle en [database-tests/](database-tests/).

### Contrato y seguridad de la API
- **Contrato con Pact (7 casos):** detecta si la API cambia algo que usa la web. Más detalle en [contract-tests/](contract-tests/).
- **Seguridad con OWASP ZAP:** escaneo pasivo y activo que falla si hay un riesgo alto. Más detalle en [security-tests/](security-tests/).
- Los dos usan una copia local de la API en Docker: no se ataca ningún servicio público.

### API con REST Assured + Java (11 tests + 3 de bugs conocidos)
- Autenticación, CRUD completo (crear, consultar, buscar, PUT, PATCH, borrar y comprobar 404) y validación con **JSON Schema**.
- Casos negativos: modificar sin token, borrar con token inválido y recurso inexistente.
- Cada test crea sus propios datos, así que se pueden ejecutar en cualquier orden; si restful-booker se reinicia a mitad, Surefire reintenta el test una vez.
- Los 3 bugs de la API tienen su test en `KnownApiBugsTest`, enlazado al bug de Jira con `@Issue`.

### API (16 peticiones · 28 aserciones)
- **Health check** y tiempo de respuesta.
- **Autenticación:** obtención de token y credenciales incorrectas.
- **Flujo CRUD encadenado:** crear → consultar → buscar → actualizar (PUT) → actualizar parcial (PATCH) → borrar → verificar 404. El `bookingid` y el token se pasan entre peticiones con variables.
- **Validación de esquema** JSON de la respuesta.
- **Casos negativos:** modificar sin token, borrar con token inválido, recurso inexistente y body incompleto.
- Datos de prueba **aleatorios** en cada ejecución (`$randomFirstName`…) para que las pruebas sean independientes.

🐞 Durante las pruebas se documentaron **20 bugs** (5 de API, 8 en la UI, 2 de accesibilidad y 5 en la app móvil) → ver [docs/BUGS.md](docs/BUGS.md).

---

## Gestión de pruebas en Jira

| Qué | Dónde |
|---|---|
| 12 casos de prueba y 5 bugs, listos para importar | [docs/jira/](docs/jira/) (CSV + guía) |
| Requisito → caso → test → resultado | [docs/TRAZABILIDAD.md](docs/TRAZABILIDAD.md) |
| Estado de los casos y bugs según el resultado | [scripts/jira_sync.py](scripts/jira_sync.py) (API REST de Jira Cloud) |
| Enlaces del reporte a Jira | `@TmsLink("QA-4")` en cada test y `@Issue("QA-19")` en los de bugs conocidos |

Cada test de Selenium empieza por el ID de su caso (`tc04_...` → `TC-SEL-04`), que en Jira es la etiqueta `tc-sel-04`. Después de cada run en CI, el script:
- **si el test pasa**, mueve el caso a *Finalizado*; si tenía un bug automático abierto, comenta que ya no se reproduce y lo cierra;
- **si falla**, mueve el caso a *En revisión* y comenta en el bug abierto de ese caso, o crea uno nuevo enlazado al caso si no existe. Las credenciales van en GitHub Secrets.

| Casos y bugs en Jira | Resultado en GitHub Actions |
|---|---|
| ![Lista de Jira](docs/jira/img/jira-lista.png) | ![Resumen de Actions](docs/jira/img/actions-resumen.png) |

**Comentario automático del pipeline en un bug abierto** (el test sigue fallando, así que el bug se actualiza en vez de duplicarse):

![Comentario automático en Jira](docs/jira/img/jira-comentario-bug.png)

---

## Estructura

```
├── ui-tests/
│   ├── pages/          # Page Objects (login, inventario, carrito, checkout)
│   ├── tests/          # tests de pytest
│   └── conftest.py     # fixtures (p. ej. usuario ya logueado)
├── selenium-tests/     # Maven: pages/, tests/, support/ (driver, capturas)
├── bdd-tests/          # Maven: escenarios de Cucumber, pasos y Page Objects
├── serenity-tests/     # Maven: Screenplay con Serenity BDD (web y API)
├── mobile-tests/       # flujos de Maestro para Android
├── appium-tests/       # Maven: Page Objects y tests de Appium
├── database-tests/     # pytest: esquema, consultas y auditorías en SQL
├── contract-tests/     # Pact: contrato entre la web y la API
├── security-tests/     # plan de OWASP ZAP y descripción de la API
├── performance/k6/     # pruebas de carga y estrés
├── api-tests/
│   ├── rest-assured/   # Maven: tests de API en Java
│   └── postman/        # colección y environment de Postman
├── docs/
│   ├── PLAN-DE-PRUEBAS.md # alcance, riesgos y criterios
│   ├── BUGS.md         # bugs encontrados
│   ├── SESION-EXPLORATORIA.md # pruebas manuales
│   ├── TRAZABILIDAD.md # matriz de trazabilidad
│   ├── ROADMAP.md      # próximos pasos
│   └── jira/           # CSV de casos y bugs + guía de Jira
├── scripts/            # resumen para GitHub Actions, conversión a Allure y sincronización con Jira
├── .github/workflows/  # pipeline de CI
├── compose.yaml        # suites y servicios en Docker (imágenes en docker/)
├── pytest.ini          # configuración: navegador, capturas, trazas, reporte
└── package.json        # Newman para ejecutar la colección desde consola
```

---

## Cómo ejecutarlo

### Con Docker, sin instalar nada más
```bash
docker compose run --rm sql         # base de datos, con PostgreSQL
docker compose run --rm api         # colección de Postman
docker compose run --rm contract    # contrato con Pact
docker compose run --rm security    # escaneo con OWASP ZAP
docker compose down                 # al terminar
```

Levantan su propia copia de la API y de la base de datos. Las demás suites necesitan un navegador o un emulador y se ejecutan como se explica a continuación.

### Tests de UI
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

### Tests de Selenium
Requisitos: Java 17+, Maven y Chrome (Selenium Manager descarga el driver solo).

```bash
cd selenium-tests
mvn test                                    # suite normal, headless
mvn test -Dheadless=false -Dbrowser=firefox # ver el navegador / usar Firefox
mvn test -Pknown-bugs                       # solo los tests de bugs conocidos (fallan)
```

Reportes en `selenium-tests/target/surefire-reports/` y capturas de los fallos en `target/screenshots/`.

### Escenarios de Cucumber
Requisitos: Java 17+, Maven y Chrome o Firefox.

```bash
cd bdd-tests
mvn test                                # suite normal, headless
mvn test -Dcucumber.filter.tags=@smoke  # solo los críticos
mvn test -Pknown-bugs                   # solo los bugs conocidos (fallan)
```

Reporte: `bdd-tests/target/cucumber/reporte.html`.

### Flujos móviles con Maestro
Requisitos: [Maestro CLI](https://docs.maestro.dev/maestro-cli/how-to-install-maestro-cli), Java 17+, `adb` y un emulador o móvil Android conectado.

```bash
mobile-tests/run.sh               # instala la app y ejecuta los flujos
mobile-tests/run.sh known-bugs    # solo los bugs conocidos (fallan)
```

### Tests móviles con Appium
Requisitos: Java 17+, Maven, Node.js, `adb` y un emulador o móvil Android conectado.

```bash
npm install -g appium@4.1.0
appium driver install uiautomator2@10.12.0
appium-tests/run.sh
```

### Screenplay con Serenity
```bash
cd serenity-tests
mvn clean verify                  # suite normal
mvn clean verify -Pknown-bugs     # solo los bugs conocidos (fallan)
```

Informe: `serenity-tests/target/site/serenity/index.html`.

### Pruebas de base de datos
```bash
cd database-tests
pip install -r requirements.txt
pytest                      # SQLite en memoria, sin instalar nada más
```

### Pruebas de accesibilidad
Con el entorno de los tests de UI ya instalado, más `npm ci` (instala axe-core):
```bash
pytest -m a11y
```

### Pruebas de rendimiento
Requisito: [k6](https://grafana.com/docs/k6/latest/set-up/install-k6/).
```bash
k6 run performance/k6/load-test.js      # carga
k6 run performance/k6/stress-test.js    # estrés
```
Para el reporte HTML: `K6_WEB_DASHBOARD=true K6_WEB_DASHBOARD_EXPORT=reports/k6-load.html k6 run ...`

### Tests de API con REST Assured
Requisitos: Java 17+ y Maven.

```bash
cd api-tests/rest-assured
mvn test                 # suite normal
mvn test -Pknown-bugs    # los 3 bugs conocidos (fallan)
```

### Reporte de Allure en local
Después de ejecutar los tests de Java (requiere Node.js):
```bash
npx allure-commandline serve selenium-tests/target/allure-results
```

### Tests de API con Postman
Requisitos: Node.js 18+

```bash
npm install
npm run test:api
```

Reporte: `reports/api-report.html`.

También se puede importar la colección y el environment de `api-tests/postman/` en Postman y ejecutarla con el **Collection Runner**.

---

## Ver los resultados en GitHub Actions

En la pestaña **Actions**, al abrir cualquier ejecución:
- **Summary** muestra una tabla con cada prueba de UI y de API y su resultado (generada por [scripts/test_summary.py](scripts/test_summary.py) a partir de los reportes JUnit).
- El job **Reporte Allure** publica el reporte combinado (Selenium, REST Assured, Cucumber, Serenity, Maestro, Appium y SQL) en GitHub Pages con historial y tendencias: pasos de cada test, severidad, responsable, ambiente y categorías propias (*bug conocido* frente a *fallo nuevo*, definidas en [allure/categories.json](allure/categories.json)). Incluye siempre los 18 tests de bugs conocidos, en rojo. Los 5 de Selenium y REST Assured enlazan a su bug en Jira, que se actualiza con los de Selenium solo en la ejecución semanal o manual.
- Al final de esa misma página, en **Artifacts**, se descargan los reportes completos: `ui-report`, `api-report`, `cucumber-report`, `serenity-report`, `maestro-report`, `appium-report` y `security-report`, entre otros.

---

## Decisiones técnicas

- **¿Por qué Playwright y Selenium?** Playwright tiene esperas automáticas y mejores herramientas de depuración (Trace Viewer, Codegen); Selenium + Java sigue siendo el estándar en muchas empresas. Tener ambos muestra las diferencias en la práctica: en Selenium las esperas explícitas, los diálogos y la gestión del driver se hacen a mano.
- **¿Por qué REST Assured si ya hay Postman?** Postman sirve para explorar y documentar la API; REST Assured la prueba como código, con el mismo control de versiones, revisión y reutilización que el resto del proyecto. Comparar ambos sobre la misma API muestra las ventajas de cada uno.
- **¿Por qué Cucumber solo en reglas de negocio?** Gherkin aporta cuando alguien no técnico necesita leer o validar el caso, como un cálculo de impuestos. Para comprobar un checkbox solo añadiría una capa más, así que los tests de Selenium existentes no se reescribieron.
- **¿Por qué Maestro y Appium?** Los flujos de Maestro se leen casi como un caso de prueba manual y esperan solos a que la pantalla responda. Appium exige más código e infraestructura, pero permite usar Java completo y controlar el dispositivo. La comparación está en [appium-tests/](appium-tests/).
- **¿Por qué Serenity además de Cucumber?** Para mostrar el patrón Screenplay donde aporta: escenarios con varios usuarios que mezclan API y web. La tienda se queda con Page Objects, que ahí bastan.
- **¿Por qué una copia local de la API en algunas pruebas?** No depende de que la web pública funcione, permite un escaneo de seguridad sin perjudicar a nadie y se puede modificar para comprobar que el contrato detecta los cambios.
- **Reintentos con motivo:** solo por fallos conocidos de las webs públicas. Las suites de restful-booker se repiten una vez, porque la API se reinicia y borra sus datos, y Serenity reintenta la preparación (iniciar sesión y crear una habitación) si el hotel devuelve un error `5xx`. En los demás casos se corrige la causa.
- **Reporte legible:** los métodos de los Page Objects llevan `@Step`, así cada test se lee como una lista de pasos (*Abrir login → Iniciar sesión como 'tomsmith'*); la contraseña aparece enmascarada.
- **Bugs conocidos aparte:** un test que falla siempre por un bug ya registrado no debe poner el pipeline en rojo, pero tampoco se borra: se ejecuta aparte, aparece en el reporte y, en el caso de Selenium, actualiza su bug en Jira cada semana.
- **Page Object Model:** los selectores están en un solo sitio, así que si cambia la web solo hay que tocar la página correspondiente, no todos los tests.
- **Fixtures de pytest:** `inventory_page` deja al usuario ya logueado, lo que evita repetir el login en cada test.
- **Tests de API independientes:** cada ejecución crea sus propios datos y los borra al final.

---

## Próximos pasos

Está previsto añadir un pipeline en **Azure DevOps**. El diseño y los requisitos están en [docs/ROADMAP.md](docs/ROADMAP.md).
