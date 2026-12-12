# Matriz de trazabilidad (Selenium)

Requisito → caso de prueba (Jira) → test automatizado → último resultado.
La clave de Jira (`QA-n`) se asigna al importar [jira/test-cases.csv](jira/test-cases.csv); cada caso lleva la etiqueta `tc-sel-NN`, que es la que usa el pipeline para encontrarlo.

| Requisito | Caso | Jira | Test automatizado | Resultado |
|---|---|---|---|:---:|
| REQ-01 El usuario accede con credenciales válidas | TC-SEL-01 | QA-? | `LoginTest.tc01_validLoginOpensSecureArea` | ✅ |
| REQ-02 Credenciales inválidas se rechazan con un mensaje claro | TC-SEL-02 | QA-? | `LoginTest.tc02_invalidLoginShowsError` (3 datos) | ✅ |
| REQ-03 Tras el logout no se puede volver al área segura | TC-SEL-03 | QA-? | `LoginTest.tc03_logoutEndsSession` | ✅ |
| REQ-04 El contenido asíncrono se muestra al terminar la carga | TC-SEL-04 | QA-? | `DynamicContentTest.tc04_dynamicContentAppears` (2 datos) | ✅ |
| REQ-05 Los diálogos JS responden a la acción del usuario | TC-SEL-05 | QA-? | `AlertsTest.tc05_acceptAlert` | ✅ |
| REQ-05 | TC-SEL-06 | QA-? | `AlertsTest.tc06_dismissConfirm` | ✅ |
| REQ-05 | TC-SEL-07 | QA-? | `AlertsTest.tc07_typeIntoPrompt` | ✅ |
| REQ-06 Los controles de formulario guardan la selección | TC-SEL-08 | QA-? | `FormElementsTest.tc08_toggleCheckboxes` | ✅ |
| REQ-06 | TC-SEL-09 | QA-? | `FormElementsTest.tc09_selectDropdownOption` | ✅ |
| REQ-07 El usuario puede subir un archivo | TC-SEL-10 | QA-? | `UploadTest.tc10_uploadFile` | ✅ |
| REQ-08 Las imágenes de la página cargan | TC-SEL-11 | QA-? | `KnownBugsTest.tc11_allImagesLoad` | ❌ BUG-04 |
| REQ-09 Los textos no tienen erratas | TC-SEL-12 | QA-? | `KnownBugsTest.tc12_noTypos` | ❌ BUG-05 |

**Cobertura:** 9 requisitos · 12 casos · 12 automatizados (100 %) · 10 pasan · 2 fallan por bugs conocidos.

> Los requisitos están redactados a partir del comportamiento de la app de demo (no tiene documentación oficial de requisitos).
