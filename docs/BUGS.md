# Bugs y comportamientos inesperados encontrados

| Origen | Bugs | Detectados con |
|---|---|---|
| API restful-booker | BUG-01 a 03 | Postman y REST Assured |
| the-internet | BUG-04 y 05 | Selenium |
| saucedemo, accesibilidad | BUG-06 y 07 | axe-core |
| saucedemo, reglas de negocio | BUG-08 a 11 | Cucumber |
| My Demo App (Android) | BUG-12 a 16 | Maestro |
| Shady Meadows B&B (hotel) | BUG-17 | Serenity |

## API restful-booker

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

---

## Bugs de reglas de negocio (saucedemo.com, Cucumber)

Los escenarios están en [bugs_conocidos.feature](../bdd-tests/src/test/resources/features/bugs_conocidos.feature) y se lanzan con `mvn test -Pknown-bugs` desde `bdd-tests/`.

### BUG-08 · Se puede comprar con el carrito vacío

| Campo | Valor |
|---|---|
| Severidad | Alta |
| Caso | TC-BDD-09 |
| Usuario | `standard_user` |
| Pasos | Iniciar sesión y abrir el carrito sin añadir productos |
| Resultado esperado | El botón *Checkout* no está disponible |
| Resultado obtenido | El botón está habilitado y permite iniciar la compra |
| Impacto | Se pueden crear pedidos sin productos |

---

### BUG-09 · El carrito de un usuario aparece en la cuenta de otro

| Campo | Valor |
|---|---|
| Severidad | Alta |
| Caso | TC-BDD-10 |
| Pasos | 1. Entrar como `standard_user` y añadir un producto · 2. Cerrar sesión · 3. Entrar como `visual_user` en el mismo navegador |
| Resultado esperado | El segundo usuario ve su propio carrito, vacío |
| Resultado obtenido | Ve el producto que añadió el primero |
| Causa probable | El carrito se guarda en `localStorage` con la clave `cart-contents`, sin asociarla al usuario, y no se borra al cerrar sesión |
| Impacto | Privacidad y compras equivocadas en equipos compartidos |

---

### BUG-10 · El subtotal muestra errores de coma flotante

| Campo | Valor |
|---|---|
| Severidad | Media |
| Caso | TC-BDD-11 |
| Usuario | `standard_user` |
| Pasos | Añadir *Bike Light* ($9.99) y *Fleece Jacket* ($49.99) y llegar al resumen |
| Resultado esperado | `Item total: $59.98` |
| Resultado obtenido | `Item total: $59.980000000000004` |
| Causa probable | Los precios se suman como `double` y el subtotal se muestra sin redondear; el impuesto y el total sí se redondean |
| Cómo se detecta | Solo ocurre con algunas combinaciones de productos: se calcularon todas las de hasta tres para elegir una que lo reproduce |

---

### BUG-11 · El perfil `error_user` no puede terminar la compra

| Campo | Valor |
|---|---|
| Severidad | Alta |
| Caso | TC-BDD-12 |
| Pasos | Entrar como `error_user`, añadir un producto y pulsar *Finish* en el resumen |
| Resultado esperado | Se confirma el pedido |
| Resultado obtenido | La página no avanza y no muestra ningún error |
| Nota | Es un fallo que saucedemo introduce a propósito en este perfil para practicar |

---

## Bugs de la app Android (My Demo App 2.3.0, Maestro)

Los flujos están en [known-bugs](../mobile-tests/maestro/known-bugs/) y se lanzan con `mobile-tests/run.sh known-bugs`. Es una app de demostración, así que parte de estos defectos son intencionados. Se localizaron revisando el código fuente de la app y se confirmaron en un emulador con Android 11.

### BUG-12 · Añadir una camiseta Bolt suma 10 unidades

| Campo | Valor |
|---|---|
| Severidad | Alta |
| Caso | TC-MOB-10 |
| Pasos | Abrir *Sauce Labs Bolt T-Shirt*, dejar la cantidad en 1 y pulsar *Add to cart* |
| Resultado esperado | El carrito tiene 1 unidad |
| Resultado obtenido | El carrito tiene 10 unidades |
| Impacto | Se cobra diez veces el importe. Con otros productos no ocurre, así que un único caso de carrito no lo detectaría |

---

### BUG-13 · El login acepta cualquier contraseña

| Campo | Valor |
|---|---|
| Severidad | Crítica |
| Caso | TC-MOB-11 |
| Pasos | Entrar como `bod@example.com` con una contraseña incorrecta |
| Resultado esperado | Se rechaza el acceso con un mensaje |
| Resultado obtenido | Se inicia sesión |
| Impacto | No hay autenticación real: solo se comprueba que los campos no estén vacíos |

---

### BUG-14 · El pago acepta números de tarjeta inválidos

| Campo | Valor |
|---|---|
| Severidad | Media |
| Caso | TC-MOB-12 |
| Pasos | Escribir `1` como número de tarjeta y pulsar *Review Order* |
| Resultado esperado | Aviso *"Value looks invalid."* |
| Resultado obtenido | Se pasa a la revisión del pedido |

---

### BUG-15 · El aviso del campo *Country* está incompleto

| Campo | Valor |
|---|---|
| Severidad | Baja |
| Caso | TC-MOB-13 |
| Pasos | Pulsar *To Payment* con los datos de envío vacíos |
| Resultado esperado | Un mensaje como *"Please provide your country."* |
| Resultado obtenido | *"Please provide your"* |

---

### BUG-16 · La app se cierra al abrir algunos productos

| Campo | Valor |
|---|---|
| Severidad | Crítica |
| Caso | TC-MOB-14 |
| Pasos | Abrir la app y tocar el segundo producto del catálogo |
| Resultado esperado | Se abre la ficha del producto |
| Resultado obtenido | La app se cierra |
| Causa | El [código del catálogo](https://github.com/saucelabs/my-demo-app-android/blob/2.3.0/app/src/main/java/com/saucelabs/mydemoapp/android/view/fragments/ProductCatalogFragment.java) usa una lista fija de 6 elementos con un valor nulo en la segunda posición |
| Alcance | Depende de la posición y no del producto. Según el código, también falla del séptimo en adelante |

---

## Bugs del hotel (automationintesting.online, Serenity)

### BUG-17 · Los mensajes de los huéspedes se pueden leer sin iniciar sesión

| Campo | Valor |
|---|---|
| Severidad | Alta |
| Caso | TC-SER-05 |
| Endpoint | `GET /api/message` |
| Pasos | Pedir la lista de mensajes sin enviar el token de sesión |
| Resultado esperado | `403 Forbidden`, como al crear una habitación sin sesión |
| Resultado obtenido | `200 OK` con el nombre y el asunto de cada mensaje |
| Causa probable | Borrar o marcar un mensaje como leído sí recibe el token; [las consultas](https://github.com/mwinteringham/restful-booker-platform/blob/trunk/message/src/main/java/com/automationintesting/api/MessageController.java) no |
| Impacto | Exposición de datos personales. Según el código, el detalle de cada mensaje, con correo y teléfono, tampoco pide sesión |

---

### BUG-18 · La página se rompe al reservar unas fechas ya ocupadas

| Campo | Valor |
|---|---|
| Severidad | Alta |
| Caso | TC-SER-06 |
| Pasos | 1. Reservar una habitación del 10 al 12 de marzo<br>2. Con otro huésped, abrir la misma habitación del 11 al 13<br>3. Rellenar los datos y pulsar *Reserve Now* |
| Resultado esperado | Un aviso de que esas fechas no están disponibles |
| Resultado obtenido | *"This page couldn't load"*. Se pierden los datos escritos |
| Causa | El servidor responde bien (`409`), pero esa respuesta no incluye la lista `errors` que [el formulario](https://github.com/mwinteringham/restful-booker-platform/blob/trunk/assets/src/components/BookingForm.tsx) da por hecha: `Cannot read properties of undefined (reading 'length')` |
| Impacto | El huésped no sabe si ha reservado ni qué debe cambiar |

---

### BUG-19 · Se aceptan reservas en fechas pasadas

| Campo | Valor |
|---|---|
| Severidad | Media |
| Caso | TC-SER-07 |
| Endpoint | `POST /api/booking` |
| Pasos | Reservar una habitación del 1 al 3 de enero de 2020 |
| Resultado esperado | `400 Bad Request` |
| Resultado obtenido | `201 Created`, y la web muestra *"Booking Confirmed"* |
| Impacto | Reservas imposibles que falsean los informes de ocupación |

---

### BUG-20 · El total es negativo si la salida es anterior a la entrada

| Campo | Valor |
|---|---|
| Severidad | Media |
| Caso | TC-SER-08 |
| Pasos | 1. En la portada, elegir entrada el 12/06/2027 y salida el 10/06/2027<br>2. Pulsar *Check Availability* y abrir una habitación |
| Resultado esperado | El buscador no acepta esas fechas |
| Resultado obtenido | *"£100 x -2 nights"* y un total de *£-160* |
| Alcance | Con fechas no válidas en la dirección, el total es *£NaN* |
| Atenuante | El servidor rechaza la reserva, así que no se llega a cobrar |

---

### OBS-03 · Los avisos del formulario de reserva no indican el campo

Con el formulario vacío aparecen textos como *"size must be between 3 and 18"* o *"must not be empty"*, sin decir a qué campo corresponden.

### OBS-04 · Cargas que no terminan

`/reservation/999999` (habitación inexistente) y `/reservation/1` (sin fechas) muestran un indicador de carga sin fin, en vez de un aviso o un calendario vacío.

### OBS-05 · El enlace *Amenities* no funciona

Apunta a `/#amenities`, pero la portada no tiene esa sección.

---

## Hallazgos del escaneo de seguridad (restful-booker, OWASP ZAP)

### OBS-06 · Buscar reservas con una fecha no válida devuelve `500`

`GET /booking?checkin=hola` responde `500 Internal Server Error`; lo correcto sería `400 Bad Request`. Es el mismo problema que BUG-01: un error del cliente se trata como un fallo del servidor. Reproducido en la copia local de la API.
