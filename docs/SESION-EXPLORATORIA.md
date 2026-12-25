# Sesión de pruebas exploratorias

## Misión

> Explorar la **reserva de una habitación desde la web** con fechas fuera de lo normal, para descubrir si el huésped puede ver precios incorrectos o quedarse sin saber qué ha pasado.

| | |
|---|---|
| **Aplicación** | [Shady Meadows B&B](https://automationintesting.online) 2.2 (hotel de práctica) |
| **Fecha** | 24 de diciembre de 2026 |
| **Por qué aquí** | Los tests automatizados comprobaban las reservas por la API. La pantalla de reserva no se había probado |
| **Entorno** | Chromium de escritorio, 1280 px, controlado con Playwright para guardar capturas y errores de consola |
| **Datos** | Una habitación propia y huéspedes ficticios, borrados al terminar |

**Ideas de partida:** valores límite en las fechas, estados que otra persona ha cambiado (habitación ya ocupada) y direcciones manipuladas.

## Qué se probó

| # | Prueba | Resultado |
|---|---|---|
| 1 | Reserva normal de 2 noches | ✅ Se confirma. 2 × £321 + £40 de cargos = £682 |
| 2 | Formulario vacío | ⚠️ Avisa, pero con mensajes que no dicen a qué campo se refieren → OBS-03 |
| 3 | Fechas ya reservadas por otra persona | ❌ La página se rompe → **BUG-18** |
| 4 | Fechas de 2020 | ❌ Se confirma la reserva → **BUG-19** |
| 5 | Salida anterior a la entrada, desde el buscador de la portada | ❌ Total de −£160 → **BUG-20** |
| 6 | Enviar la reserva con las fechas al revés | ❌ El servidor la rechaza, pero la página se rompe igual que en BUG-18 |
| 7 | Fechas que no son fechas en la dirección | ❌ Muestra `£NaN` → anotado en BUG-20 |
| 8 | Habitación que no existe | ⚠️ Se queda cargando sin avisar → OBS-04 |
| 9 | Habitación sin fechas en la dirección | ⚠️ El panel de reserva no termina de cargar → OBS-04 |
| 10 | Enlace *Amenities* del menú | ⚠️ No lleva a ningún sitio → OBS-05 |

| BUG-18: fechas ocupadas | BUG-20: fechas al revés |
|---|---|
| ![Página rota al reservar](img/bug-18-pagina-rota.png) | ![Total negativo](img/bug-20-total-negativo.png) |

## Conclusiones

- **El servidor evita la doble reserva, pero la web no sabe explicarlo.** Los tests de API pasaban (TC-SER-04) y aun así el huésped veía una página rota.
- **La web confía en las fechas que recibe:** ni el buscador ni la ficha comprueban su orden.
- **De la exploración a la automatización:** los tres bugs tienen ya su test (TC-SER-06 a 08) y su ficha en [BUGS.md](BUGS.md#bugs-del-hotel-automationintestingonline-serenity).

## Qué queda por explorar

- Selección de fechas arrastrando en el calendario.
- La misma pantalla en un móvil y con lector de pantalla.
- Panel de administración: editar o borrar una habitación que tiene reservas.
