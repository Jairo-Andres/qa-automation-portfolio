# BDD con Cucumber

Reglas de negocio de [saucedemo.com](https://www.saucedemo.com) escritas en **Gherkin en español** y automatizadas con Java, Cucumber y Selenium.

La suite de Playwright ya cubre el login, el carrito y la compra básica de esta tienda. Aquí se prueba lo que un analista o un *product owner* querría leer y validar: importes, conservación del carrito y acceso a páginas protegidas.

```gherkin
Escenario: TC-BDD-02 · Quitar un producto actualiza el importe
  Dado que tengo en el carrito "Sauce Labs Backpack, Sauce Labs Fleece Jacket"
  Cuando quito "Sauce Labs Fleece Jacket" del carrito
  Y llego al resumen del pedido
  Entonces el subtotal es $29.99, el impuesto $2.40 y el total $32.39
```

## Características

| Archivo | Casos | Qué valida |
|---|---|---|
| [resumen_pedido.feature](src/test/resources/features/resumen_pedido.feature) | TC-BDD-01, 02 | Subtotal, impuesto del 8 % y total |
| [carrito.feature](src/test/resources/features/carrito.feature) | TC-BDD-03 a 06 | El carrito se conserva al salir o cancelar y se vacía al comprar |
| [acceso.feature](src/test/resources/features/acceso.feature) | TC-BDD-07, 08 | Ninguna página interna se abre sin sesión |
| [bugs_conocidos.feature](src/test/resources/features/bugs_conocidos.feature) | TC-BDD-09 a 12 | Comportamiento esperado que hoy falla (BUG-08 a 11) |

## Ejecución

Requisitos: Java 17+, Maven y Chrome o Firefox.

```bash
cd bdd-tests
mvn test                                    # suite normal, headless
mvn test -Dcucumber.filter.tags=@smoke      # solo los críticos
mvn test -Dcucumber.filter.tags=@TC-BDD-03  # un caso concreto
mvn test -Dheadless=false -Dbrowser=firefox # ver el navegador
mvn test -Pknown-bugs                       # bugs conocidos (fallan)
```

El reporte de Cucumber queda en `target/cucumber/` (`reporte.html` o `bugs-conocidos.html`) y los resultados de Allure en `target/allure-results/`.

## Organización

```
src/test/
├── resources/features/     # escenarios en Gherkin
└── java/com/jairo/qa/bdd/
    ├── steps/              # traducen cada frase a acciones, sin selectores
    ├── pages/              # Page Objects: el único sitio con selectores
    └── support/            # navegador, hooks y tipos de parámetro
```

- **Un navegador por escenario**, compartido entre las clases de pasos con PicoContainer, sin variables estáticas.
- **Tipos de parámetro propios:** `{precio}` convierte `$32.39` en `BigDecimal` y `{productos}` convierte una lista separada por comas.
- **Pasos declarativos:** los escenarios dicen *qué* hace el cliente, no en qué botón pulsa.
