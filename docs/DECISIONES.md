# Decisiones técnicas

[← Volver al README](../README.md)

- **¿Por qué Playwright y Selenium?** Playwright tiene esperas automáticas y mejores herramientas de depuración (Trace Viewer, Codegen); Selenium + Java sigue siendo el estándar en muchas empresas. Tener ambos muestra las diferencias en la práctica: en Selenium las esperas explícitas, los diálogos y la gestión del driver se hacen a mano.
- **¿Por qué REST Assured si ya hay Postman?** Postman sirve para explorar y documentar la API; REST Assured la prueba como código, con el mismo control de versiones, revisión y reutilización que el resto del proyecto. Comparar ambos sobre la misma API muestra las ventajas de cada uno.
- **¿Por qué Cucumber solo en reglas de negocio?** Gherkin aporta cuando alguien no técnico necesita leer o validar el caso, como un cálculo de impuestos. Para comprobar un checkbox solo añadiría una capa más, así que los tests de Selenium existentes no se reescribieron.
- **¿Por qué Maestro y Appium?** Los flujos de Maestro se leen casi como un caso de prueba manual y esperan solos a que la pantalla responda. Appium exige más código e infraestructura, pero permite usar Java completo y controlar el dispositivo. La comparación está en [appium-tests/](../appium-tests/).
- **¿Por qué Serenity además de Cucumber?** Para mostrar el patrón Screenplay donde aporta: escenarios con varios usuarios que mezclan API y web. La tienda se queda con Page Objects, que ahí bastan.
- **¿Por qué una copia local de la API en algunas pruebas?** No depende de que la web pública funcione, permite un escaneo de seguridad sin perjudicar a nadie y se puede modificar para comprobar que el contrato detecta los cambios.
- **Reintentos con motivo:** solo por fallos conocidos de las webs públicas. Las suites de restful-booker se repiten una vez, porque la API se reinicia y borra sus datos, y Serenity reintenta la preparación (iniciar sesión y crear una habitación) si el hotel devuelve un error `5xx`. En los demás casos se corrige la causa.
- **Reporte legible:** los métodos de los Page Objects llevan `@Step`, así cada test se lee como una lista de pasos (*Abrir login → Iniciar sesión como 'tomsmith'*); la contraseña aparece enmascarada.
- **Bugs conocidos aparte:** un test que falla siempre por un bug ya registrado no debe poner el pipeline en rojo, pero tampoco se borra: se ejecuta aparte, aparece en el reporte y, en el caso de Selenium, actualiza su bug en Jira cada semana.
- **Page Object Model:** los selectores están en un solo sitio, así que si cambia la web solo hay que tocar la página correspondiente, no todos los tests.
- **Fixtures de pytest:** `inventory_page` deja al usuario ya logueado, lo que evita repetir el login en cada test.
- **Tests de API independientes:** cada ejecución crea sus propios datos y los borra al final.
