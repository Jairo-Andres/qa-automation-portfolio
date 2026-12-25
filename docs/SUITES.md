# Qué se prueba en cada suite

[← Volver al README](../README.md)

## UI (15 tests)
- **Login:** acceso correcto y 4 casos negativos (usuario bloqueado, contraseña incorrecta, campos vacíos), usando tests parametrizados.
- **Carrito:** añadir uno o varios productos, verificar el contador y eliminar productos.
- **Checkout:** compra completa end-to-end y validación de campos obligatorios del formulario.
- **Ordenación:** por precio (ascendente y descendente) y por nombre (Z-A).

## Accesibilidad con axe-core (7 tests)
- Auditoría **WCAG 2.1 A/AA** de login, error de login, productos, carrito y checkout: falla si aparece una violación crítica o grave.
- Navegación **solo con teclado** por el formulario de login (WCAG 2.1.1).
- 2 buenas prácticas incumplidas registradas como bugs (BUG-06 y BUG-07), con `xfail(strict=True)`.
- El detalle de cada auditoría queda en `reports/accessibility/*.json`.

## Rendimiento con k6
- Flujo de usuario: crear reserva → consultarla → buscarla por nombre, con *checks* en cada respuesta.
- **Carga** (en cada push): 10 usuarios simultáneos durante 1 minuto. Umbrales: p95 < 800 ms, p99 < 1,5 s, crear reserva p95 < 1 s, menos del 1 % de errores. Si se incumplen, el job falla.
- **Estrés** (semanal o manual): escalones de 10, 20 y 30 usuarios para ver dónde empieza a degradarse la API.
- Reporte HTML del panel de k6 en *Artifacts* y tabla de resultados en el resumen del run.
- La carga es moderada a propósito: restful-booker es un servicio público y gratuito.

## UI con Selenium + Java (13 tests · 12 casos)
- **Login:** acceso correcto, 3 combinaciones inválidas (`@ParameterizedTest`) y logout que bloquea el área segura.
- **Esperas explícitas:** contenido que aparece tras una carga asíncrona (`WebDriverWait`, sin `Thread.sleep`).
- **Alertas JavaScript:** alert, confirm y prompt.
- **Formularios:** checkboxes, lista desplegable (`Select`) y subida de archivos.
- **Bugs conocidos:** 2 tests que hoy fallan por defectos reales de la app (imágenes rotas y una errata intermitente); se ejecutan aparte para no bloquear el pipeline.
- Se ejecuta en **Chrome y Firefox** en paralelo (matriz de GitHub Actions).
- Captura de pantalla automática al fallar (también adjunta en Allure) y navegador configurable (`-Dbrowser=chrome|firefox`, `-Dheadless=false`).

## BDD con Cucumber (8 casos + 4 de bugs conocidos)
- **Resumen del pedido:** subtotal, impuesto del 8 % y total con distintas combinaciones de productos.
- **Carrito:** se conserva al cerrar sesión o cancelar la compra y se vacía al confirmarla.
- **Acceso:** ninguna página interna se abre sin iniciar sesión.
- Escenarios declarativos en español, que se pueden leer sin saber programar.
- Más detalle en [bdd-tests/](../bdd-tests/).

## Móvil con Maestro (9 flujos + 5 de bugs conocidos)
- **Login:** acceso correcto, usuario bloqueado, campos obligatorios y cierre de sesión.
- **Carrito y catálogo:** total según la cantidad, vaciado y orden por precio.
- **Compra completa:** de la ficha del producto a la confirmación, con gastos de envío.
- Emulador Android con aceleración KVM en GitHub Actions.
- Más detalle en [mobile-tests/](../mobile-tests/).

## Móvil con Appium + Java (5 tests)
- Login, usuario bloqueado, cantidades, compra completa y app en segundo plano.
- Page Objects por pantalla y comparación con Maestro sobre la misma app.
- Más detalle en [appium-tests/](../appium-tests/).

## Screenplay con Serenity (4 casos + 4 de bugs conocidos)
- Escenarios que combinan la API y la web, con varios usuarios a la vez.
- Mensajes de los huéspedes, habitaciones nuevas y reservas que se solapan.
- Datos únicos por escenario, que se borran al terminar.
- Más detalle en [serenity-tests/](../serenity-tests/).

## Base de datos con SQL (13 casos · 40 pruebas)
- **Integridad:** restricciones, claves foráneas, reservas que no se solapan y transacciones.
- **Consultas de negocio:** `JOIN`, agregaciones y funciones de ventana, con resultados calculados a mano.
- **Auditoría de datos:** encuentra duplicados, registros huérfanos, solapes y cobros de más en datos importados.
- Las mismas pruebas en PostgreSQL y SQLite.
- Más detalle en [database-tests/](../database-tests/).

## Contrato y seguridad de la API
- **Contrato con Pact (7 casos):** detecta si la API cambia algo que usa la web. Más detalle en [contract-tests/](../contract-tests/).
- **Seguridad con OWASP ZAP:** escaneo pasivo y activo que falla si hay un riesgo alto. Más detalle en [security-tests/](../security-tests/).
- Los dos usan una copia local de la API en Docker: no se ataca ningún servicio público.

## API con REST Assured + Java (11 tests + 3 de bugs conocidos)
- Autenticación, CRUD completo (crear, consultar, buscar, PUT, PATCH, borrar y comprobar 404) y validación con **JSON Schema**.
- Casos negativos: modificar sin token, borrar con token inválido y recurso inexistente.
- Cada test crea sus propios datos, así que se pueden ejecutar en cualquier orden; si restful-booker se reinicia a mitad, Surefire reintenta el test una vez.
- Los 3 bugs de la API tienen su test en `KnownApiBugsTest`, enlazado al bug de Jira con `@Issue`.

## API (16 peticiones · 28 aserciones)
- **Health check** y tiempo de respuesta.
- **Autenticación:** obtención de token y credenciales incorrectas.
- **Flujo CRUD encadenado:** crear → consultar → buscar → actualizar (PUT) → actualizar parcial (PATCH) → borrar → verificar 404. El `bookingid` y el token se pasan entre peticiones con variables.
- **Validación de esquema** JSON de la respuesta.
- **Casos negativos:** modificar sin token, borrar con token inválido, recurso inexistente y body incompleto.
- Datos de prueba **aleatorios** en cada ejecución (`$randomFirstName`…) para que las pruebas sean independientes.

🐞 Durante las pruebas se documentaron **20 bugs** (5 de API, 8 en la UI, 2 de accesibilidad y 5 en la app móvil) → ver [docs/BUGS.md](BUGS.md).
