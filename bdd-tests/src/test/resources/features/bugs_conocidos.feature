# language: es
@known-bug
Característica: Bugs conocidos de la tienda
  Escenarios que describen el comportamiento ESPERADO y hoy fallan por defectos registrados en docs/BUGS.md.
  Se excluyen de la ejecución normal para no bloquear el pipeline; se lanzan con: mvn test -Pknown-bugs

  @TC-BDD-09 @severity=critical
  Escenario: TC-BDD-09 · No se puede comprar con el carrito vacío (BUG-08)
    Dado que inicié sesión como cliente
    Y que mi carrito está vacío
    Entonces no puedo iniciar la compra

  @TC-BDD-10 @severity=critical
  Escenario: TC-BDD-10 · Cada usuario tiene su propio carrito (BUG-09)
    Dado que inicié sesión como cliente
    Y que tengo en el carrito "Sauce Labs Backpack"
    Cuando cierro sesión
    Y otra persona inicia sesión con el perfil "visual_user" en el mismo navegador
    Entonces el carrito queda vacío

  @TC-BDD-11 @severity=normal
  Escenario: TC-BDD-11 · El subtotal se muestra con dos decimales (BUG-10)
    Dado que inicié sesión como cliente
    Y que tengo en el carrito "Sauce Labs Bike Light, Sauce Labs Fleece Jacket"
    Cuando llego al resumen del pedido
    Entonces el subtotal es $59.98, el impuesto $4.80 y el total $64.78

  @TC-BDD-12 @severity=critical
  Escenario: TC-BDD-12 · El perfil error_user puede terminar su compra (BUG-11)
    Dado que inicié sesión con el perfil "error_user"
    Y que tengo en el carrito "Sauce Labs Backpack"
    Cuando llego al resumen del pedido
    Y confirmo el pedido
    Entonces la tienda confirma el pedido
