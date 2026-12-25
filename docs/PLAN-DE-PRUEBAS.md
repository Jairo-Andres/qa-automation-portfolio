# Plan de pruebas

Qué se prueba en este proyecto, con qué prioridad y cuándo se da por bueno. El detalle de cada caso está en la [matriz de trazabilidad](TRAZABILIDAD.md) y el de cada defecto, en [BUGS.md](BUGS.md).

## 1. Contexto y objetivo

Se prueban cinco aplicaciones públicas de demostración como si fueran productos reales. El objetivo es comprobar sus flujos principales en cada cambio y dar información clara para decidir si una versión se puede publicar.

| Aplicación | Tipo | Función principal |
|---|---|---|
| [saucedemo](https://www.saucedemo.com) | Web | Comprar en una tienda |
| [My Demo App](https://github.com/saucelabs/my-demo-app-android) 2.3.0 | Android | Comprar en la misma tienda desde el móvil |
| [restful-booker](https://restful-booker.herokuapp.com/apidoc/index.html) | API REST | Gestionar reservas |
| [Shady Meadows B&B](https://automationintesting.online) | Web y API | Reservar habitaciones y atender a huéspedes |
| [the-internet](https://the-internet.herokuapp.com) | Web | Practicar controles difíciles de automatizar |

Como no hay requisitos oficiales, se han redactado a partir del comportamiento observado y de lo que esperaría un usuario.

## 2. Alcance

**Incluido:** pruebas funcionales de web, API y Android; reglas de negocio; integridad de datos con SQL; contrato y seguridad de la API; accesibilidad (WCAG 2.1 A/AA) y rendimiento de la API.

**Fuera de alcance:**

| Qué | Motivo |
|---|---|
| Ataques y carga alta contra las webs públicas | Son servicios de terceros. El escaneo de seguridad se hace sobre una [copia local](../security-tests/) y la carga es moderada |
| iOS | Requiere macOS; la prioridad es Android |
| Safari y Edge | Edge comparte motor con Chrome y Safari requiere macOS |
| Base de datos de las aplicaciones | No hay acceso. Las pruebas de SQL usan una [base de reservas propia](../database-tests/) |
| Pagos reales | Las tiendas simulan el cobro |

## 3. Riesgos del producto

Deciden qué se prueba primero. Prioridad = impacto × probabilidad.

| Riesgo | Impacto | Probabilidad | Prioridad | Cómo se cubre |
|---|:---:|:---:|:---:|---|
| Entra alguien sin autorización o se ven datos de otra persona | Alto | Alta | **P1** | Login, sesión y permisos en web, API y móvil; escaneo con OWASP ZAP |
| No se puede terminar una compra | Alto | Media | **P1** | Compra completa en Playwright, Cucumber, Maestro y Appium |
| El importe cobrado es incorrecto | Alto | Media | **P1** | Impuestos, totales y cantidades en Cucumber, Maestro y Appium |
| Se reserva dos veces la misma habitación | Alto | Media | **P1** | Fechas que se solapan en Serenity y en la base de datos |
| La API pierde datos o cambia su formato | Alto | Baja | **P2** | CRUD completo y JSON Schema en Postman y REST Assured; contrato con Pact |
| La API responde lento con varios usuarios | Medio | Media | **P2** | Umbrales de k6 |
| Hay personas que no pueden usar la tienda | Medio | Media | **P2** | axe-core y navegación con teclado |
| Un control falla en un navegador concreto | Medio | Baja | **P3** | Selenium en Chrome y Firefox |

## 4. Estrategia

- **La capa más baja que detecte el fallo.** Los códigos de respuesta y los formatos se comprueban en la API; la interfaz se reserva para lo que ve el usuario.
- **Cada herramienta tiene su papel.** Donde dos cubren lo mismo (Playwright y Selenium, Maestro y Appium, Postman y REST Assured) es para compararlas. En un proyecto real se elegiría una; los motivos están en las [decisiones técnicas](../README.md#decisiones-técnicas).
- **Técnicas de diseño:** clases de equivalencia (credenciales válidas e inválidas), valores límite (longitud del asunto, cantidad cero), transición de estados (sesión y carrito) y casos negativos.
- **Datos propios:** los tests que crean reservas, habitaciones o mensajes usan datos únicos, y Serenity borra los suyos al terminar.

**Se automatiza** lo que se repite en cada versión, tiene un resultado claro y cubre un riesgo P1 o P2. **Se deja manual** la exploración, la usabilidad, el aspecto visual y lo que cambia demasiado como para compensar su mantenimiento. Ejemplo: [sesión exploratoria de la reserva del hotel](SESION-EXPLORATORIA.md), con 3 bugs que la automatización no había visto.

## 5. Entornos y ejecución

| Cuándo | Qué se ejecuta |
|---|---|
| Cada push y pull request | Todas las suites, la carga de k6 y los bugs conocidos |
| Cada push a `main` | Lo anterior y la publicación del [reporte de Allure](https://jairo-andres.github.io/qa-automation-portfolio/) |
| Lunes o a mano | Lo anterior, la prueba de estrés y la actualización de los bugs conocidos en Jira |
| En local, antes de subir | Los críticos: `pytest -m smoke` o `mvn test -Dcucumber.filter.tags=@smoke` |

Todo corre en GitHub Actions sobre Ubuntu, con Java 21, Chrome, Firefox, Chromium y un emulador de Android 11 (API 30).

## 6. Criterios de entrada y salida

**Para empezar:** la aplicación responde, la versión del APK es la esperada (se comprueba su SHA-256) y cada caso tiene un requisito o un riesgo asociado.

**Para aprobar una versión:**

- [ ] Pasan todos los casos, salvo los bugs ya registrados.
- [ ] No hay bugs abiertos de severidad crítica o alta.
- [ ] Ninguna página auditada tiene violaciones WCAG críticas o graves.
- [ ] La API cumple los umbrales: p95 < 800 ms, p99 < 1,5 s y menos del 1 % de errores.
- [ ] Todo fallo está analizado: es un bug, un problema del test o una caída del entorno.

**Para detener las pruebas:** la aplicación no responde o falla el login, porque el resto de resultados no sería fiable.

## 7. Gestión de defectos

| Severidad | Criterio | Bloquea la versión |
|---|---|:---:|
| **Crítica** | Fallo de seguridad grave o cierre de la aplicación | Sí |
| **Alta** | Una función principal falla o expone datos, sin alternativa razonable | Sí |
| **Media** | Falla una función secundaria o hay alternativa | No |
| **Baja** | Detalle visual, de texto o de convención | No |

1. Se reproduce a mano y se descarta que sea un fallo del test o del entorno.
2. Se documenta con pasos, resultado esperado y resultado obtenido.
3. Se automatiza un test que describe el comportamiento **correcto**. Falla mientras el bug exista y se ejecuta aparte, sin bloquear el pipeline.
4. Cuando el test pasa, el bug está corregido y el caso vuelve a la suite normal.

## 8. Riesgos de la ejecución

| Riesgo | Respuesta |
|---|---|
| Las webs de demo se caen o reinician sus datos | Datos nuevos en cada test, un reintento en las suites de restful-booker y otro, con aviso, al preparar habitaciones en Serenity |
| Tests intermitentes | Esperas explícitas, sin pausas fijas; se corrige la causa en vez de ignorar el fallo |
| Otras personas usan el mismo entorno | Valores únicos y limpieza al terminar |
| Falla la descarga de dependencias | Caché por módulo y reintentos |

## 9. Estado actual

20 bugs abiertos: 2 críticos, 6 altos, 6 medios y 6 bajos. Aplicando los criterios de la sección 6:

| Aplicación | Bugs críticos o altos | Valoración |
|---|---|---|
| My Demo App | BUG-12, BUG-13 y BUG-16 | ❌ **No publicar:** acepta cualquier contraseña y se cierra al abrir algunos productos |
| saucedemo | BUG-08, BUG-09 y BUG-11 | ❌ **No publicar:** el carrito de un usuario aparece en la cuenta de otro |
| Shady Meadows B&B | BUG-17 y BUG-18 | ❌ **No publicar:** expone datos de los huéspedes y se rompe al elegir fechas ocupadas |
| restful-booker | Ninguno | ✅ **Apta**, con 3 bugs que no bloquean |
| the-internet | Ninguno | ✅ **Apta**, con 2 bugs que no bloquean |

Varios de estos fallos son intencionados, porque son aplicaciones pensadas para practicar. Se valoran como si no lo fueran.
