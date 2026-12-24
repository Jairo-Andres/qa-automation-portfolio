"""La base de datos rechaza por sí misma los datos incorrectos, aunque la aplicación falle."""
import sqlite3

import allure
import psycopg
import pytest

pytestmark = allure.feature("Integridad y reglas de negocio")

INTEGRITY_ERRORS = (sqlite3.IntegrityError, psycopg.IntegrityError)
BOOK = """INSERT INTO booking (id, guest_id, room_id, check_in, check_out, status)
          VALUES (:id, :guest, :room, :check_in, :check_out, :status)"""


def book(db, check_in, check_out, *, id=50, guest=2, room=1, status="confirmed"):
    db.execute(BOOK, id=id, guest=guest, room=room, check_in=check_in, check_out=check_out, status=status)


def rejected_by(rule: str):
    """Comprueba también qué regla lo rechaza, para que el test no pase por otro motivo."""
    return pytest.raises(INTEGRITY_ERRORS, match=f"(?i){rule}")


@allure.title("TC-SQL-01 · Se rechazan los valores no válidos")
@pytest.mark.parametrize("sql, rule", [
    ("INSERT INTO guest VALUES (50, '  ', 'x@example.com')", "guest_name_not_blank"),
    ("INSERT INTO guest VALUES (50, 'Otra Ana', 'ANA@example.com')", "guest_email_unique"),
    ("INSERT INTO room VALUES (50, '101', 'Single', 10000)", "room_number_unique|room.number"),
    ("INSERT INTO room VALUES (50, '301', 'Penthouse', 10000)", "room_type_valid"),
    ("INSERT INTO room VALUES (50, '301', 'Single', 0)", "room_price_positive"),
    ("INSERT INTO payment VALUES (50, 1, -100)", "payment_amount_positive"),
], ids=["nombre en blanco", "correo repetido", "habitacion repetida", "tipo desconocido", "precio cero", "pago negativo"])
def test_invalid_values_are_rejected(hotel, sql, rule):
    with rejected_by(rule):
        hotel.execute(sql)


@allure.title("TC-SQL-02 · No hay reservas ni pagos sin su registro principal")
@pytest.mark.parametrize("sql", [
    "INSERT INTO booking VALUES (50, 99, 1, '2027-04-01', '2027-04-02', 'confirmed')",
    "INSERT INTO booking VALUES (50, 1, 99, '2027-04-01', '2027-04-02', 'confirmed')",
    "INSERT INTO payment VALUES (50, 99, 100)",
    "DELETE FROM guest WHERE id = 1",
], ids=["guest_id inexistente", "room_id inexistente", "booking_id inexistente", "borrar guest con reservas"])
def test_references_are_enforced(hotel, sql):
    with rejected_by("foreign key constraint"):
        hotel.execute(sql)


@allure.title("TC-SQL-03 · La salida tiene que ser posterior a la entrada")
@pytest.mark.parametrize("check_out", ["2027-04-10", "2027-04-09"], ids=["misma fecha", "fecha anterior"])
def test_check_out_must_be_after_check_in(hotel, check_out):
    with rejected_by("booking_dates_in_order"):
        book(hotel, "2027-04-10", check_out)


# La habitación 1 está reservada del 1 al 4 de marzo
@allure.title("TC-SQL-04 · Se rechazan las reservas que se solapan")
@pytest.mark.parametrize("check_in, check_out", [
    ("2027-03-01", "2027-03-04"),
    ("2027-02-27", "2027-03-02"),
    ("2027-03-03", "2027-03-06"),
    ("2027-03-02", "2027-03-03"),
    ("2027-02-27", "2027-03-06"),
], ids=["mismas fechas", "por el principio", "por el final", "por dentro", "por fuera"])
def test_overlapping_bookings_are_rejected(hotel, check_in, check_out):
    with rejected_by("booking_no_overlap"):
        book(hotel, check_in, check_out)


@allure.title("TC-SQL-05 · Se aceptan las reservas que no se solapan")
@pytest.mark.parametrize("check_in, check_out, extra", [
    ("2027-03-04", "2027-03-05", {}),
    ("2027-02-27", "2027-03-01", {}),
    ("2027-03-01", "2027-03-04", {"room": 4}),
    ("2027-03-01", "2027-03-04", {"status": "cancelled"}),
], ids=["entra al salir la otra", "sale al entrar la otra", "en otra habitacion", "cancelada"])
def test_compatible_bookings_are_accepted(hotel, check_in, check_out, extra):
    book(hotel, check_in, check_out, **extra)
    assert hotel.query("SELECT check_in, check_out FROM booking WHERE id = 50") == [(check_in, check_out)]


@allure.title("TC-SQL-06 · Una reserva modificada tampoco puede solaparse")
@pytest.mark.parametrize("sql", [
    "UPDATE booking SET status = 'confirmed' WHERE id = 4",
    "UPDATE booking SET check_in = '2027-03-11' WHERE id = 3",
], ids=["reactivar una cancelada", "adelantar la entrada"])
def test_updates_cannot_create_overlaps(hotel, sql):
    with rejected_by("booking_no_overlap"):
        hotel.execute(sql)


@allure.title("TC-SQL-07 · Si falla el pago, la reserva tampoco se guarda")
def test_booking_and_payment_are_saved_together(hotel):
    with rejected_by("payment_amount_positive"):
        with hotel.transaction():
            book(hotel, "2027-04-01", "2027-04-02")
            hotel.execute("INSERT INTO payment VALUES (50, 50, 0)")
    assert hotel.query("SELECT COUNT(*) FROM booking WHERE id = 50") == [(0,)]
