# Screenplay con Serenity BDD

Pruebas de [Shady Meadows B&B](https://automationintesting.online), un hotel ficticio creado para practicar ([restful-booker-platform](https://github.com/mwinteringham/restful-booker-platform)). Combinan **la web y la API en un mismo escenario** con el patrón *Screenplay*.

```gherkin
Escenario: TC-SER-03 · Una habitación nueva se puede consultar en la web con su precio
  Dado que Luis, de recepción, ha creado una habitación "Suite" de 321 libras    # API
  Cuando Ana abre la página de esa habitación                                    # web
  Entonces ve una "Suite" a 321 libras por noche
```

## Casos

| Caso | Qué valida | Usa |
|---|---|---|
| TC-SER-01 | Un mensaje enviado desde la web llega al panel de recepción | Web, con dos usuarios |
| TC-SER-02 | Un asunto demasiado corto se rechaza con un aviso | Web |
| TC-SER-03 | Una habitación nueva se puede consultar en la web con su precio | API y web |
| TC-SER-04 | Una habitación no se reserva dos veces en las mismas fechas | API |
| TC-SER-05 `known-bug` | Los mensajes solo se leen con sesión iniciada (BUG-17) | API |
| TC-SER-06 `known-bug` | La web avisa si las fechas están ocupadas (BUG-18) | API y web |
| TC-SER-07 `known-bug` | No se aceptan reservas en fechas pasadas (BUG-19) | API |
| TC-SER-08 `known-bug` | El total nunca es negativo (BUG-20) | API y web |

Los tres últimos salieron de una [sesión exploratoria](../docs/SESION-EXPLORATORIA.md).

## Page Object y Screenplay

En [bdd-tests](../bdd-tests/) los pasos usan Page Objects, organizados por página. Aquí se organizan por lo que hace cada persona:

```java
actor.attemptsTo(SignInByApi.asReceptionist(), CreateRoom.ofType("Suite", 321));
```

| Concepto | En este módulo |
|---|---|
| **Actores** | Ana y Marta (huéspedes) y Luis (recepción), cada uno con su propio navegador |
| **Habilidades** | Usar la web y llamar a la API |
| **Tareas** (`tasks/`) | `SendMessage`, `CreateRoom`, `BookRoom`… |
| **Preguntas** (`questions/`) | `LastResponse.status()` |

## Ejecución

Requisitos: Java 17+, Maven y Chrome o Firefox.

```bash
cd serenity-tests
mvn clean verify                              # suite normal e informe
mvn clean verify -Dwebdriver.driver=firefox   # con Firefox
mvn clean verify -Pknown-bugs                 # bugs conocidos (fallan)
```

El informe de Serenity queda en `target/site/serenity/index.html`. Los resultados también se suman al reporte común de Allure.

**Entorno compartido:** la web es pública y la usa más gente. Cada escenario crea datos únicos y los borra al terminar.

**Entorno inestable:** el hotel responde a veces con un error `5xx` al iniciar sesión o al dar de alta una habitación. Como son pasos de preparación, se intentan hasta 5 veces, con esperas crecientes. Cada fallo queda en el informe de Serenity y como aviso en GitHub Actions. Lo que comprueba cada escenario nunca se reintenta.
