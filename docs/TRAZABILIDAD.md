# Matriz de trazabilidad

## UI con Selenium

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

## Reglas de negocio con Cucumber

Los casos de BDD y móvil tampoco están importados en Jira. El ID de cada caso es también una etiqueta de Cucumber, así que se puede ejecutar por separado: `mvn test -Dcucumber.filter.tags=@TC-BDD-03`.

| Requisito | Caso | Escenario | Resultado |
|---|---|---|:---:|
| REQ-10 El total es la suma de los productos más un 8 % de impuesto | TC-BDD-01 | Desglose correcto (3 combinaciones) | ✅ |
| REQ-10 | TC-BDD-02 | Quitar un producto actualiza el importe | ✅ |
| REQ-10 | TC-BDD-11 | El subtotal se muestra con dos decimales | ❌ BUG-10 |
| REQ-11 El carrito se conserva hasta terminar la compra | TC-BDD-03 | Cerrar sesión y volver a entrar | ✅ |
| REQ-11 | TC-BDD-04 | Cancelar en los datos de envío | ✅ |
| REQ-11 | TC-BDD-05 | Cancelar en el resumen | ✅ |
| REQ-11 | TC-BDD-06 | Se vacía al confirmar el pedido | ✅ |
| REQ-12 Cada usuario tiene su propio carrito | TC-BDD-10 | Otro usuario en el mismo navegador | ❌ BUG-09 |
| REQ-13 Las páginas internas exigen sesión | TC-BDD-07 | Abrir 5 páginas sin sesión | ✅ |
| REQ-13 | TC-BDD-08 | Abrir el catálogo tras cerrar sesión | ✅ |
| REQ-14 Solo se compra con productos en el carrito | TC-BDD-09 | Comprar con el carrito vacío | ❌ BUG-08 |
| REQ-15 Un pedido válido se confirma | TC-BDD-06 | Confirmar el pedido | ✅ |
| REQ-15 | TC-BDD-12 | Confirmar con el perfil `error_user` | ❌ BUG-11 |

**Cobertura:** 6 requisitos · 12 casos · 8 pasan · 4 fallan por bugs conocidos.

## App Android con Maestro

| Requisito | Caso | Flujo | Resultado |
|---|---|---|:---:|
| REQ-16 Solo entran usuarios válidos | TC-MOB-01 | Login correcto | ✅ |
| REQ-16 | TC-MOB-02 | Usuario bloqueado | ✅ |
| REQ-16 | TC-MOB-03 | Usuario y contraseña obligatorios | ✅ |
| REQ-16 | TC-MOB-11 | Contraseña incorrecta | ❌ BUG-13 |
| REQ-17 El usuario puede cerrar sesión | TC-MOB-04 | Cierre de sesión con confirmación | ✅ |
| REQ-18 El carrito refleja cantidades e importes | TC-MOB-05 | Total según la cantidad | ✅ |
| REQ-18 | TC-MOB-06 | Bajar la cantidad a cero | ✅ |
| REQ-18 | TC-MOB-10 | Añadir una camiseta Bolt | ❌ BUG-12 |
| REQ-19 El catálogo se puede ordenar por precio | TC-MOB-07 | Orden ascendente y descendente | ✅ |
| REQ-20 Se puede abrir la ficha de cualquier producto | TC-MOB-14 | Segundo producto del catálogo | ❌ BUG-16 |
| REQ-21 La compra valida los datos y suma el envío | TC-MOB-08 | Compra completa | ✅ |
| REQ-21 | TC-MOB-09 | Datos de envío obligatorios | ✅ |
| REQ-21 | TC-MOB-12 | Tarjeta inválida | ❌ BUG-14 |
| REQ-21 | TC-MOB-13 | Aviso del campo país | ❌ BUG-15 |

**Cobertura:** 6 requisitos · 14 casos · 9 pasan · 5 fallan por bugs conocidos.

## App Android con Appium

| Requisito | Caso | Test | Resultado |
|---|---|---|:---:|
| REQ-16 Solo entran usuarios válidos | TC-APP-01 | Login correcto | ✅ |
| REQ-16 | TC-APP-02 | Usuario bloqueado | ✅ |
| REQ-18 El carrito refleja cantidades e importes | TC-APP-03 | Varias unidades desde la ficha | ✅ |
| REQ-18 | TC-APP-04 | App en segundo plano | ✅ |
| REQ-21 La compra valida los datos y suma el envío | TC-APP-05 | Compra completa | ✅ |

**Cobertura:** 3 requisitos · 5 casos · 5 pasan.

## Hotel con Serenity

| Requisito | Caso | Escenario | Resultado |
|---|---|---|:---:|
| REQ-22 Los mensajes de los huéspedes llegan a recepción | TC-SER-01 | Mensaje enviado desde la web | ✅ |
| REQ-22 | TC-SER-02 | Asunto demasiado corto | ✅ |
| REQ-23 Las habitaciones creadas se pueden consultar en la web | TC-SER-03 | Habitación nueva con su precio | ✅ |
| REQ-24 Una habitación no se reserva dos veces en las mismas fechas | TC-SER-04 | Fechas que se solapan | ✅ |
| REQ-25 Los datos de los huéspedes solo se ven con sesión | TC-SER-05 | Lista de mensajes sin sesión | ❌ BUG-17 |
| REQ-24 | TC-SER-06 | La web avisa si las fechas están ocupadas | ❌ BUG-18 |
| REQ-30 Solo se reservan fechas futuras y en orden | TC-SER-07 | Reserva en fechas pasadas | ❌ BUG-19 |
| REQ-30 | TC-SER-08 | Total con las fechas al revés | ❌ BUG-20 |

**Cobertura:** 5 requisitos · 8 casos · 4 pasan · 4 fallan por bugs conocidos. Los tres últimos salieron de la [sesión exploratoria](SESION-EXPLORATORIA.md).

## Base de datos con SQL

| Requisito | Casos | Resultado |
|---|---|:---:|
| REQ-26 La base rechaza datos no válidos o sin su registro principal | TC-SQL-01 a 03 | ✅ |
| REQ-24 Una habitación no se reserva dos veces en las mismas fechas | TC-SQL-04 a 06 | ✅ |
| REQ-27 Una reserva y su pago se guardan juntos o no se guardan | TC-SQL-07 | ✅ |
| REQ-28 Las consultas de negocio calculan bien | TC-SQL-08 a 11 | ✅ |
| REQ-29 La auditoría detecta errores en datos importados | TC-SQL-12 y 13 | ✅ |

**Cobertura:** 5 requisitos · 13 casos · 13 pasan.

## Contrato de la API con Pact

| Requisito | Casos | Resultado |
|---|---|:---:|
| REQ-31 La API cumple lo que la web del hotel espera de ella | TC-CON-01 a 07 | ✅ |

**Cobertura:** 1 requisito · 7 casos · 7 pasan.

> Los requisitos están redactados a partir del comportamiento de las apps de demo (no tienen documentación oficial de requisitos).
