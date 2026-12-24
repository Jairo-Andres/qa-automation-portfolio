# language: es
Característica: Resumen del pedido
  Como cliente de la tienda
  quiero ver el desglose del pedido antes de confirmarlo
  para saber exactamente cuánto voy a pagar.

  Regla: El total es la suma de los productos más un 8 % de impuesto

    Antecedentes:
      Dado que inicié sesión como cliente

    @TC-BDD-01 @smoke @severity=blocker
    Esquema del escenario: TC-BDD-01 · Desglose correcto con <caso>
      Dado que tengo en el carrito "<productos>"
      Cuando llego al resumen del pedido
      Entonces el subtotal es <subtotal>, el impuesto <impuesto> y el total <total>

      Ejemplos:
        | caso           | productos                                                                    | subtotal | impuesto | total  |
        | un producto    | Sauce Labs Backpack                                                          | $29.99   | $2.40    | $32.39 |
        | dos productos  | Sauce Labs Bike Light, Sauce Labs Onesie                                     | $17.98   | $1.44    | $19.42 |
        | tres productos | Sauce Labs Backpack, Sauce Labs Bike Light, Sauce Labs Bolt T-Shirt          | $55.97   | $4.48    | $60.45 |

    @TC-BDD-02 @severity=critical
    Escenario: TC-BDD-02 · Quitar un producto actualiza el importe
      Dado que tengo en el carrito "Sauce Labs Backpack, Sauce Labs Fleece Jacket"
      Cuando quito "Sauce Labs Fleece Jacket" del carrito
      Y llego al resumen del pedido
      Entonces el subtotal es $29.99, el impuesto $2.40 y el total $32.39
