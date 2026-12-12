# Matriz de trazabilidad (Selenium)

Requisito → caso de prueba (Jira) → test automatizado → último resultado.
Las claves de Jira se asignaron al importar [jira/test-cases.csv](jira/test-cases.csv); cada caso lleva la etiqueta `tc-sel-NN`, que es la que usa el pipeline para encontrarlo.

| Requisito | Caso | Jira | Test automatizado | Resultado |
|---|---|---|---|:---:|
| REQ-01 El usuario accede con credenciales válidas | TC-SEL-01 | QA-4 | `LoginTest.tc01_validLoginOpensSecureArea` | ✅ |
| REQ-02 Credenciales inválidas se rechazan con un mensaje claro | TC-SEL-02 | QA-5 | `LoginTest.tc02_invalidLoginShowsError` (3 datos) | ✅ |
| REQ-03 Tras el logout no se puede volver al área segura | TC-SEL-03 | QA-6 | `LoginTest.tc03_logoutEndsSession` | ✅ |
| REQ-04 El contenido asíncrono se muestra al terminar la carga | TC-SEL-04 | QA-7 | `DynamicContentTest.tc04_dynamicContentAppears` (2 datos) | ✅ |
| REQ-05 Los diálogos JS responden a la acción del usuario | TC-SEL-05 | QA-8 | `AlertsTest.tc05_acceptAlert` | ✅ |
| REQ-05 | TC-SEL-06 | QA-9 | `AlertsTest.tc06_dismissConfirm` | ✅ |
| REQ-05 | TC-SEL-07 | QA-10 | `AlertsTest.tc07_typeIntoPrompt` | ✅ |
| REQ-06 Los controles de formulario guardan la selección | TC-SEL-08 | QA-11 | `FormElementsTest.tc08_toggleCheckboxes` | ✅ |
| REQ-06 | TC-SEL-09 | QA-12 | `FormElementsTest.tc09_selectDropdownOption` | ✅ |
| REQ-07 El usuario puede subir un archivo | TC-SEL-10 | QA-13 | `UploadTest.tc10_uploadFile` | ✅ |
| REQ-08 Las imágenes de la página cargan | TC-SEL-11 | QA-14 | `KnownBugsTest.tc11_allImagesLoad` | ❌ BUG-04 |
| REQ-09 Los textos no tienen erratas | TC-SEL-12 | QA-15 | `KnownBugsTest.tc12_noTypos` | ❌ BUG-05 |

**Cobertura:** 9 requisitos · 12 casos · 12 automatizados (100 %) · 10 pasan · 2 fallan por bugs conocidos.

## API con REST Assured

Los casos de API no están importados en Jira como tareas; los 3 tests de bugs conocidos enlazan a su bug con `@Issue`.

| Caso | Test | Bug en Jira | Resultado |
|---|---|---|:---:|
| TC-API-01…11 | `BookingApiTest` (health, auth, CRUD, esquema, negativos) | — | ✅ |
| TC-API-12 | `KnownApiBugsTest.tc12_incompleteBodyReturns400` | QA-16 (BUG-01) | ❌ |
| TC-API-13 | `KnownApiBugsTest.tc13_deleteReturns200or204` | QA-17 (BUG-02) | ❌ |
| TC-API-14 | `KnownApiBugsTest.tc14_badCredentialsReturn401` | QA-18 (BUG-03) | ❌ |

> Los requisitos están redactados a partir del comportamiento de la app de demo (no tiene documentación oficial de requisitos).
