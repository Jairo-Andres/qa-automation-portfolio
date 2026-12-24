# Pruebas de base de datos con SQL

Comprueban una base de datos de reservas de hotel: qué datos acepta, si sus consultas calculan bien y cómo detectar errores en datos importados. Las mismas pruebas se ejecutan en **SQLite** y en **PostgreSQL**.

Ninguna de las aplicaciones de demo da acceso a su base de datos, así que el esquema y los datos son propios.

## Casos

| Caso | Qué valida |
|---|---|
| TC-SQL-01 | Se rechazan los valores no válidos: correo repetido, precio cero, tipo desconocido… |
| TC-SQL-02 | No hay reservas ni pagos sin su registro principal |
| TC-SQL-03 | La salida es posterior a la entrada |
| TC-SQL-04 a 06 | Dos reservas de la misma habitación no se solapan, ni al crearlas ni al modificarlas |
| TC-SQL-07 | Si falla el pago, la reserva tampoco se guarda |
| TC-SQL-08 a 11 | Ingresos, importes pendientes, habitaciones libres y clasificación de huéspedes |
| TC-SQL-12 y 13 | La auditoría encuentra los errores de unos datos importados, sin falsos avisos |

Son 13 casos y 40 pruebas, contando sus combinaciones de datos.

## Qué SQL se usa

| Técnica | Dónde |
|---|---|
| `LEFT JOIN` con agregación, sin perder los tipos sin reservas | [revenue_by_room_type.sql](queries/revenue_by_room_type.sql) |
| Sumar antes del `JOIN` para no contar un importe varias veces | [pending_balance.sql](queries/pending_balance.sql) |
| `NOT EXISTS` y rangos de fechas | [free_rooms.sql](queries/free_rooms.sql) |
| Funciones de ventana (`RANK`) | [guest_ranking.sql](queries/guest_ranking.sql) |
| `GROUP BY … HAVING` para buscar duplicados | [duplicate_emails.sql](audits/duplicate_emails.sql) |
| Una tabla unida consigo misma | [overlapping_bookings.sql](audits/overlapping_bookings.sql) |
| Restricciones, triggers y transacciones | [schema/](schema/) |

La regla de no solaparse muestra una diferencia real entre motores: PostgreSQL la resuelve con una [restricción de exclusión](schema/postgresql/overlap_rule.sql) y SQLite necesita [triggers](schema/sqlite/overlap_rule.sql).

## Ejecución

Requisito: Python 3.10+. Por defecto usa SQLite en memoria, sin instalar ninguna base de datos.

```bash
cd database-tests
pip install -r requirements.txt
pytest
```

Con PostgreSQL, por ejemplo en Docker:

```bash
docker run --rm -d -p 5432:5432 -e POSTGRES_PASSWORD=postgres postgres:17
DATABASE_URL=postgresql://postgres:postgres@localhost:5432/postgres pytest
```

## Cómo están hechas

- **Resultados calculados a mano:** los importes esperados salen de [data/hotel.sql](data/hotel.sql), no de otra consulta.
- **Se comprueba el motivo:** cada rechazo tiene que venir de la regla correcta, no de cualquier error.
- **Aisladas:** cada prueba crea su base. En PostgreSQL trabaja en una transacción que nunca se confirma, así que no deja rastro.
- **Probadas a la inversa:** se quitaron o alteraron 30 reglas y condiciones, una a una, para confirmar que las pruebas lo detectan. Así aparecieron tres huecos, ya cubiertos.
