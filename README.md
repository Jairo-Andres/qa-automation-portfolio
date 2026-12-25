# QA Automation Portfolio

[![Tests](https://github.com/Jairo-Andres/qa-automation-portfolio/actions/workflows/tests.yml/badge.svg)](https://github.com/Jairo-Andres/qa-automation-portfolio/actions/workflows/tests.yml)
[![Reporte de Allure](https://img.shields.io/badge/Allure-ver_reporte-FF6A00)](https://jairo-andres.github.io/qa-automation-portfolio/)
[![Licencia MIT](https://img.shields.io/badge/licencia-MIT-1A7F37)](LICENSE)

**Pruebas automáticas de web, móvil, API y base de datos,** más rendimiento, seguridad y accesibilidad. Corren en GitHub Actions en cada cambio, publican un reporte de Allure y gestionan los bugs en Jira.

[**Ver el reporte**](https://jairo-andres.github.io/qa-automation-portfolio/) · [Plan de pruebas](docs/PLAN-DE-PRUEBAS.md) · [20 bugs documentados](docs/BUGS.md) · [English](README.en.md)

![Reporte de Allure: 114 casos, tendencia de las últimas ejecuciones y bugs conocidos agrupados aparte](docs/img/allure.webp)

> Los 18 casos en rojo son bugs reales de las aplicaciones de práctica. Se ejecutan aparte para que sigan visibles sin bloquear el pipeline.

## Qué incluye

| Área | Herramientas | Pruebas | Aplicación |
|---|---|---|---|
| **Web** | Playwright · pytest · Python | 15 | [saucedemo.com](https://www.saucedemo.com) |
| **Web** | Selenium · JUnit 5 · Java, en Chrome y Firefox | 13 | [the-internet](https://the-internet.herokuapp.com) |
| **BDD** | Cucumber · Gherkin en español | 12 | saucedemo.com |
| **BDD y Screenplay** | Serenity BDD, web y API juntas | 8 | [Shady Meadows B&B](https://automationintesting.online) |
| **Móvil** | Maestro · Android | 14 | [My Demo App](https://github.com/saucelabs/my-demo-app-android) |
| **Móvil** | Appium · UiAutomator2 · Java | 5 | My Demo App |
| **API** | REST Assured · JSON Schema · Java | 14 | [restful-booker](https://restful-booker.herokuapp.com/apidoc/index.html) |
| **API** | Postman · Newman | 16 peticiones, 28 aserciones | restful-booker |
| **Contrato** | Pact · Node.js | 7 | restful-booker, copia local |
| **Base de datos** | SQL · PostgreSQL y SQLite · pytest | 40 | Base de reservas propia |
| **Accesibilidad** | axe-core · Playwright (WCAG 2.1 A/AA) | 7 | saucedemo.com |
| **Rendimiento** | k6, con umbrales que hacen fallar la CI | Carga y estrés | restful-booker |
| **Seguridad** | OWASP ZAP · Docker | Escaneo pasivo y activo | restful-booker, copia local |
| **Manual** | [Sesión exploratoria](docs/SESION-EXPLORATORIA.md) | 3 bugs | Shady Meadows B&B |

Las cifras incluyen las pruebas de bugs conocidos. El detalle de cada suite está en [Qué se prueba](docs/SUITES.md).

## Cómo funciona

```mermaid
flowchart LR
    C[Cambio en el código] --> G[GitHub Actions]
    G --> P[Playwright y accesibilidad]
    G --> W[Selenium y BDD]
    G --> M[Móvil en emulador]
    G --> A[API y contrato]
    G --> D[Base de datos]
    G --> N[Rendimiento y seguridad]
    W & M & A & D --> R["Allure<br/>GitHub Pages"]
    P & N --> S["Resumen y reportes<br/>de la ejecución"]
    W -->|resultado de Selenium| J["Jira<br/>crea o actualiza el bug"]
```

## Probarlo

Con Docker, sin instalar nada más:

```bash
docker compose run --rm sql         # base de datos, con PostgreSQL
docker compose run --rm api         # colección de Postman
docker compose run --rm contract    # contrato con Pact
docker compose run --rm security    # escaneo con OWASP ZAP
docker compose down                 # al terminar
```

Pruebas web con Playwright (Python 3.10 o superior):

```bash
python -m venv .venv
source .venv/bin/activate           # Windows: .venv\Scripts\activate
pip install -r requirements.txt
playwright install chromium
pytest
```

Las demás suites se explican en [Cómo ejecutar las pruebas](docs/EJECUCION.md).

## Conexión con Jira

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

## Decisiones que explican el resto

- **Dos herramientas cuando la comparación enseña algo:** Playwright y Selenium, Maestro y Appium, Postman y REST Assured.
- **Los bugs conocidos no se esconden.** Tienen su propia prueba, que falla a propósito en una ejecución aparte.
- **Seguridad y contrato, solo sobre una copia local.** No se ataca ningún servicio público.
- **Los reintentos tienen motivo.** Solo cubren fallos conocidos de las webs públicas; en lo demás se corrige la causa.

El razonamiento completo está en [Decisiones técnicas](docs/DECISIONES.md).

## Estructura

```
ui-tests/          Playwright y accesibilidad, con Page Objects
selenium-tests/    Selenium con Java
bdd-tests/         escenarios de Cucumber en español
serenity-tests/    Screenplay con Serenity BDD
mobile-tests/      flujos de Maestro
appium-tests/      pruebas de Appium
api-tests/         REST Assured y colección de Postman
contract-tests/    contrato con Pact
database-tests/    esquema, consultas y auditorías en SQL
performance/k6/    carga y estrés
security-tests/    plan de OWASP ZAP
scripts/           resúmenes, conversión a Allure y conexión con Jira
docs/              plan, bugs, trazabilidad y guías
```

## Documentación

| Documento | Contenido |
|---|---|
| [Plan de pruebas](docs/PLAN-DE-PRUEBAS.md) | Alcance, riesgos, prioridades y criterios de salida |
| [Bugs](docs/BUGS.md) | 20 defectos: 5 de API, 8 de interfaz, 2 de accesibilidad y 5 de la app móvil |
| [Trazabilidad](docs/TRAZABILIDAD.md) | Requisito, caso, prueba y resultado |
| [Sesión exploratoria](docs/SESION-EXPLORATORIA.md) | Misión, notas y hallazgos |
| [Qué se prueba](docs/SUITES.md) | Casos de cada suite |
| [Cómo ejecutar las pruebas](docs/EJECUCION.md) | Requisitos, comandos y reportes |
| [Decisiones técnicas](docs/DECISIONES.md) | Por qué cada herramienta |
| [Jira](docs/jira/) | Casos y bugs para importar, con su guía |
| [Próximos pasos](docs/ROADMAP.md) | Pipeline en Azure DevOps |

## Licencia

Código bajo licencia [MIT](LICENSE). Las aplicaciones bajo prueba son de sus autores.

---

Hecho por [Jairo Sierra](https://www.linkedin.com/in/jairo-andres31-analyst) · parte de su [portafolio](https://portafolio-jairo-sierra.vercel.app)
