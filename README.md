# QA Automation Portfolio

![Tests](https://github.com/Jairo-Andres/qa-automation-portfolio/actions/workflows/tests.yml/badge.svg)

Proyecto de automatización de pruebas con tres suites y gestión de casos y bugs en Jira:

| Parte | Herramientas | Aplicación bajo prueba |
|---|---|---|
| **UI / E2E** | Python · Playwright · pytest · Page Object Model | [saucedemo.com](https://www.saucedemo.com) (tienda online de demo) |
| **UI / E2E** | Java · Selenium WebDriver · JUnit 5 · AssertJ · Maven · Page Object Model | [the-internet](https://the-internet.herokuapp.com) (app de demo con casos difíciles: alertas, esperas, uploads) |
| **API REST** | Postman · Newman · JSON Schema | [restful-booker](https://restful-booker.herokuapp.com/apidoc/index.html) (API de reservas de hotel) |

Las suites se ejecutan con **GitHub Actions** en cada push. Los casos de prueba y los bugs se gestionan en **Jira**, y si un test de Selenium falla el pipeline crea (o actualiza) el bug en Jira automáticamente.

---

## Qué se prueba

### UI (15 tests)
- **Login:** acceso correcto y 4 casos negativos (usuario bloqueado, contraseña incorrecta, campos vacíos), usando tests parametrizados.
- **Carrito:** añadir uno o varios productos, verificar el contador y eliminar productos.
- **Checkout:** compra completa end-to-end y validación de campos obligatorios del formulario.
- **Ordenación:** por precio (ascendente y descendente) y por nombre (Z-A).

### UI con Selenium + Java (13 tests · 12 casos)
- **Login:** acceso correcto, 3 combinaciones inválidas (`@ParameterizedTest`) y logout que bloquea el área segura.
- **Esperas explícitas:** contenido que aparece tras una carga asíncrona (`WebDriverWait`, sin `Thread.sleep`).
- **Alertas JavaScript:** alert, confirm y prompt.
- **Formularios:** checkboxes, lista desplegable (`Select`) y subida de archivos.
- **Bugs conocidos:** 2 tests que hoy fallan por defectos reales de la app (imágenes rotas y una errata intermitente); se ejecutan aparte para no bloquear el pipeline.
- Captura de pantalla automática al fallar, y navegador configurable (`-Dbrowser=chrome|firefox`, `-Dheadless=false`).

### API (16 peticiones · 28 aserciones)
- **Health check** y tiempo de respuesta.
- **Autenticación:** obtención de token y credenciales incorrectas.
- **Flujo CRUD encadenado:** crear → consultar → buscar → actualizar (PUT) → actualizar parcial (PATCH) → borrar → verificar 404. El `bookingid` y el token se pasan entre peticiones con variables.
- **Validación de esquema** JSON de la respuesta.
- **Casos negativos:** modificar sin token, borrar con token inválido, recurso inexistente y body incompleto.
- Datos de prueba **aleatorios** en cada ejecución (`$randomFirstName`…) para que las pruebas sean independientes.

🐞 Durante las pruebas se encontraron **5 bugs** (3 en la API y 2 en la UI) → ver [docs/BUGS.md](docs/BUGS.md).

---

## Gestión de pruebas en Jira

| Qué | Dónde |
|---|---|
| 12 casos de prueba y 5 bugs, listos para importar | [docs/jira/](docs/jira/) (CSV + guía) |
| Requisito → caso → test → resultado | [docs/TRAZABILIDAD.md](docs/TRAZABILIDAD.md) |
| Bug automático al fallar un test | [scripts/jira_sync.py](scripts/jira_sync.py) (API REST de Jira Cloud) |

Cada test de Selenium empieza por el ID de su caso (`tc04_...` → `TC-SEL-04`), que en Jira es la etiqueta `tc-sel-04`. Cuando falla en CI, el script busca si ya hay un bug abierto para ese caso: si existe le añade un comentario con el enlace a la ejecución, y si no crea uno nuevo y lo enlaza con el caso. Las credenciales van en GitHub Secrets.

---

## Estructura

```
├── ui-tests/
│   ├── pages/          # Page Objects (login, inventario, carrito, checkout)
│   ├── tests/          # tests de pytest
│   └── conftest.py     # fixtures (p. ej. usuario ya logueado)
├── selenium-tests/     # Maven: pages/, tests/, support/ (driver, capturas)
├── api-tests/postman/  # colección y environment de Postman
├── docs/
│   ├── BUGS.md         # bugs encontrados
│   ├── TRAZABILIDAD.md # matriz de trazabilidad
│   └── jira/           # CSV de casos y bugs + guía de Jira
├── scripts/            # resumen para GitHub Actions y sincronización con Jira
├── .github/workflows/  # pipeline de CI
├── pytest.ini          # configuración: navegador, capturas, trazas, reporte
└── package.json        # Newman para ejecutar la colección desde consola
```

---

## Cómo ejecutarlo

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

### Tests de API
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
- Al final de esa misma página, en **Artifacts**, se descargan los reportes HTML completos (`ui-report` y `api-report`).

---

## Decisiones técnicas

- **¿Por qué Playwright y Selenium?** Playwright tiene esperas automáticas y mejores herramientas de depuración (Trace Viewer, Codegen); Selenium + Java sigue siendo el estándar en muchas empresas. Tener ambos muestra las diferencias en la práctica: en Selenium las esperas explícitas, los diálogos y la gestión del driver se hacen a mano.
- **Bugs conocidos aparte:** un test que falla siempre por un bug ya registrado no debe poner el pipeline en rojo, pero tampoco se borra: se ejecuta en un job semanal que actualiza el bug en Jira.
- **Page Object Model:** los selectores están en un solo sitio, así que si cambia la web solo hay que tocar la página correspondiente, no todos los tests.
- **Fixtures de pytest:** `inventory_page` deja al usuario ya logueado, lo que evita repetir el login en cada test.
- **Tests de API independientes:** cada ejecución crea sus propios datos y los borra al final.
