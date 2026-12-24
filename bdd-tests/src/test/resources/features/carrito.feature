# language: es
Característica: Carrito de la compra
  Como cliente de la tienda
  quiero que mi carrito se conserve hasta que termine la compra
  para no tener que volver a elegir los productos.

  Antecedentes:
    Dado que inicié sesión como cliente
    Y que tengo en el carrito "Sauce Labs Backpack, Sauce Labs Bike Light"

  @TC-BDD-03 @severity=critical
  Escenario: TC-BDD-03 · El carrito se conserva al cerrar sesión y volver a entrar
    Cuando cierro sesión
    Y vuelvo a iniciar sesión como cliente
    Entonces mi carrito contiene "Sauce Labs Backpack, Sauce Labs Bike Light"

  @TC-BDD-04 @severity=normal
  Escenario: TC-BDD-04 · Cancelar en los datos de envío vuelve al carrito sin perder productos
    Cuando inicio la compra
    Y cancelo
    Entonces vuelvo a la página "Your Cart"
    Y mi carrito contiene "Sauce Labs Backpack, Sauce Labs Bike Light"

  @TC-BDD-05 @severity=normal
  Escenario: TC-BDD-05 · Cancelar en el resumen vuelve al catálogo sin perder productos
    Cuando llego al resumen del pedido
    Y cancelo
    Entonces vuelvo a la página "Products"
    Y mi carrito contiene "Sauce Labs Backpack, Sauce Labs Bike Light"

  @TC-BDD-06 @smoke @severity=critical
  Escenario: TC-BDD-06 · El carrito se vacía al confirmar el pedido
    Cuando llego al resumen del pedido
    Y confirmo el pedido
    Entonces la tienda confirma el pedido
    Y el carrito queda vacío
