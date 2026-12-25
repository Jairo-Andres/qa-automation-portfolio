# QA Automation Portfolio

🇪🇸 [Versión completa en español](README.md)

![Tests](https://github.com/Jairo-Andres/qa-automation-portfolio/actions/workflows/tests.yml/badge.svg)

📊 **[Live Allure report](https://jairo-andres.github.io/qa-automation-portfolio/)**

![Allure report: 114 cases, trend of the latest runs and known bugs grouped separately](docs/img/allure.webp)

Test automation for **web, mobile, API and database**, plus **performance**, **security** and **accessibility** testing. It runs on GitHub Actions on every push, against public demo applications and local copies. Code identifiers are in English; test names and documentation are in Spanish.

| Area | Tools |
|---|---|
| **Web UI** | Playwright (Python) · Selenium WebDriver (Java) · Page Object Model |
| **BDD** | Cucumber · Serenity BDD with the Screenplay pattern |
| **Mobile (Android)** | Maestro · Appium |
| **API** | REST Assured · Postman and Newman · JSON Schema |
| **Contract** | Pact |
| **Database** | SQL on PostgreSQL and SQLite · pytest |
| **Performance** | k6 with thresholds that fail the build |
| **Security** | OWASP ZAP against a local copy of the API |
| **Accessibility** | axe-core (WCAG 2.1 A/AA) |
| **CI and reporting** | GitHub Actions · Docker Compose · Allure · Jira |

## Highlights

- **20 documented bugs**, each with steps, expected and actual results: [docs/BUGS.md](docs/BUGS.md). Bugs covered by a known-bug test run separately, so they stay visible without blocking the pipeline.
- **Risk-based [test plan](docs/PLAN-DE-PRUEBAS.md)** with scope, priorities, and entry and exit criteria.
- **[Traceability matrix](docs/TRAZABILIDAD.md)** from requirement to test case and result.
- **[Exploratory testing session](docs/SESION-EXPLORATORIA.md)** that found three bugs the automated tests had missed.
- **Jira integration** that creates or updates bugs from Selenium results.

## Quick start

With Docker only:

```bash
docker compose run --rm sql         # database tests on PostgreSQL
docker compose run --rm api         # Postman collection
docker compose run --rm contract    # Pact contract tests
docker compose run --rm security    # OWASP ZAP scan
```

Web UI tests with Playwright (Python 3.10+):

```bash
pip install -r requirements.txt
playwright install chromium
pytest
```

Each module has its own README or a section in the [full documentation](docs/EJECUCION.md).

## Project layout

| Folder | Contents |
|---|---|
| `ui-tests/`, `selenium-tests/` | Web UI tests |
| `bdd-tests/`, `serenity-tests/` | Cucumber and Screenplay scenarios |
| `mobile-tests/`, `appium-tests/` | Android tests |
| `api-tests/`, `contract-tests/` | API and contract tests |
| `database-tests/` | Schema, business queries and data audits |
| `performance/`, `security-tests/` | k6 scripts and the ZAP plan |
| `docs/` | Test plan, bugs, traceability and exploratory session |

## License

Code under the [MIT](LICENSE) license. The applications under test belong to their authors.

---

Built by [Jairo Sierra](https://www.linkedin.com/in/jairo-andres31-analyst) · part of his [portfolio](https://portafolio-jairo-sierra.vercel.app/?lang=en)
