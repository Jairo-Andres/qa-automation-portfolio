# Bugs y comportamientos inesperados encontrados

Durante las pruebas de la API [restful-booker](https://restful-booker.herokuapp.com/apidoc/index.html) se detectaron los siguientes problemas.
Los tests de la colección están escritos para **documentar** el comportamiento real sin ocultarlo (cada uno tiene un comentario que apunta aquí).

---

### BUG-01 · Crear reserva con datos incompletos devuelve `500` en vez de `400`

| Campo | Valor |
|---|---|
| Severidad | Media |
| Endpoint | `POST /booking` |
| Pasos | Enviar un body que solo tenga `{"firstname": "SoloNombre"}` |
| Resultado esperado | `400 Bad Request` con un mensaje que indique qué campos faltan |
| Resultado obtenido | `500 Internal Server Error` |
| Impacto | El cliente no sabe qué ha hecho mal; un error de validación se trata como un fallo del servidor |

---

### BUG-02 · `DELETE /booking/{id}` devuelve `201 Created`

| Campo | Valor |
|---|---|
| Severidad | Baja |
| Endpoint | `DELETE /booking/{id}` |
| Resultado esperado | `200 OK` o `204 No Content` |
| Resultado obtenido | `201 Created` |
| Impacto | Semántica HTTP incorrecta; puede confundir a los clientes que validen el código de estado |

---

### BUG-03 · Login con credenciales incorrectas devuelve `200 OK`

| Campo | Valor |
|---|---|
| Severidad | Baja |
| Endpoint | `POST /auth` |
| Resultado esperado | `401 Unauthorized` |
| Resultado obtenido | `200 OK` con el body `{"reason": "Bad credentials"}` |
| Impacto | Los clientes tienen que leer el body para saber si el login falló |

---

### OBS-01 · `GET /ping` devuelve `201 Created`

Un health check debería devolver `200 OK`. No es grave, pero es otra inconsistencia en los códigos de estado.

---

### OBS-02 · El servidor se reinicia y borra todos los datos

restful-booker reinicia su estado periódicamente: se pierden los tokens y las reservas, y los ids vuelven a empezar desde números bajos.
Si ocurre durante una ejecución, las peticiones autenticadas devuelven `403` aunque el token se acabara de crear.
Se detectó en CI (el PATCH tardó 6 s y devolvió 403, y la siguiente reserva creada recibió el id 24). Por eso el pipeline reintenta la colección una vez si falla.

---

## Bugs encontrados con Selenium (the-internet.herokuapp.com)

Los tests que los detectan están en [KnownBugsTest.java](../selenium-tests/src/test/java/com/jairo/qa/tests/KnownBugsTest.java). Describen el comportamiento **esperado**, así que fallan mientras el bug exista; se excluyen de la ejecución normal (grupo `known-bug`) y se lanzan con `mvn test -Pknown-bugs`.

### BUG-04 · `/broken_images`: 2 de 3 imágenes no cargan

| Campo | Valor |
|---|---|
| Severidad | Media |
| Caso | TC-SEL-11 |
| Pasos | Abrir `/broken_images` |
| Resultado esperado | Las 3 imágenes se muestran |
| Resultado obtenido | `asdf.jpg` y `hjkl.jpg` devuelven 404; el navegador las deja con `naturalWidth = 0` |
| Cómo se detecta | El test evalúa `naturalWidth` de cada `<img>` con JavaScript, porque `isDisplayed()` devuelve `true` aunque la imagen esté rota |

---

### BUG-05 · `/typos`: errata aleatoria en el texto

| Campo | Valor |
|---|---|
| Severidad | Baja |
| Caso | TC-SEL-12 |
| Pasos | Recargar `/typos` varias veces |
| Resultado esperado | El texto dice *"won't"* en todas las cargas |
| Resultado obtenido | En algunas cargas aparece *"won,t"* |
| Cómo se detecta | Al ser intermitente, el test recarga la página 20 veces en la misma sesión; un fallo puntual no se vería con una sola carga |

---

## Hallazgos de accesibilidad (saucedemo.com, axe-core)

Las páginas cumplen WCAG 2.1 A/AA sin violaciones críticas ni graves. Sí incumplen dos **buenas prácticas** de accesibilidad; sus tests en [test_accessibility.py](../ui-tests/tests/test_accessibility.py) están marcados con `xfail(strict=True)`, así que si se corrigen el test avisa.

### BUG-06 · Ninguna página tiene un encabezado `<h1>`

| Campo | Valor |
|---|---|
| Severidad | Baja (impacto *moderate* según axe) |
| Regla | `page-has-heading-one` |
| Páginas | Login, productos, carrito y checkout |
| Resultado esperado | Cada página tiene un `<h1>` que resume su contenido |
| Impacto | Quien usa lector de pantalla navega por encabezados y no encuentra el título principal |

---

### BUG-07 · El mensaje de error del login usa un rol ARIA no permitido

| Campo | Valor |
|---|---|
| Severidad | Baja (impacto *minor* según axe) |
| Regla | `aria-allowed-role` |
| Pasos | Pulsar *Login* con los campos vacíos |
| Resultado esperado | El error usa un elemento y un rol ARIA compatibles (p. ej. `role="alert"` en un `<div>`) |
| Resultado obtenido | El rol se aplica sobre un `<h3>`, donde no está permitido |
| Impacto | Los lectores de pantalla pueden anunciar el error de forma incorrecta o no anunciarlo |
