# language: es
Característica: Acceso a páginas protegidas
  Como responsable de la tienda
  quiero que el catálogo y la compra exijan iniciar sesión
  para que nadie opere sin identificarse.

  @TC-BDD-07 @severity=critical
  Esquema del escenario: TC-BDD-07 · <página> no se puede abrir sin sesión
    Dado que no he iniciado sesión
    Cuando abro directamente la dirección "<dirección>"
    Entonces la tienda me pide iniciar sesión para ver "<dirección>"

    Ejemplos:
      | página        | dirección               |
      | Catálogo      | /inventory.html         |
      | Carrito       | /cart.html              |
      | Envío         | /checkout-step-one.html |
      | Resumen       | /checkout-step-two.html |
      | Confirmación  | /checkout-complete.html |

  @TC-BDD-08 @severity=critical
  Escenario: TC-BDD-08 · Tras cerrar sesión el catálogo deja de estar disponible
    Dado que inicié sesión como cliente
    Cuando cierro sesión
    Y abro directamente la dirección "/inventory.html"
    Entonces la tienda me pide iniciar sesión para ver "/inventory.html"
