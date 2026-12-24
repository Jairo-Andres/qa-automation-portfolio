"""Las consultas de negocio devuelven lo calculado a mano a partir de data/hotel.sql."""
import allure
import pytest

pytestmark = allure.feature("Consultas de negocio")


@allure.title("TC-SQL-08 · Ingresos por tipo de habitación")
def test_revenue_by_room_type(hotel):
    assert hotel.query("queries/revenue_by_room_type.sql") == [
        ("Double", 2, 45000),
        ("Single", 1, 30000),   # sin la reserva cancelada
        ("Suite", 0, 0),        # sin reservas, pero aparece
    ]


@allure.title("TC-SQL-09 · Importe pendiente de cada reserva")
def test_pending_balance(hotel):
    assert hotel.query("queries/pending_balance.sql") == [
        (2, "Ana García", 20000),   # pagada a medias
        (3, "Luis Pérez", 15000),   # sin pagos; la 1, pagada en dos partes, no aparece
    ]


@allure.title("TC-SQL-10 · Habitaciones libres entre dos fechas")
@pytest.mark.parametrize("check_in, check_out, expected", [
    ("2027-03-03", "2027-03-05", ["102", "103", "201"]),
    ("2027-03-04", "2027-03-05", ["101", "102", "103", "201"]),
    ("2027-03-01", "2027-03-31", ["103", "201"]),
], ids=["101 ocupada", "101 sale esa fecha", "todo el mes"])
def test_free_rooms(hotel, check_in, check_out, expected):
    rows = hotel.query("queries/free_rooms.sql", check_in=check_in, check_out=check_out)
    assert [number for (number,) in rows] == expected


@allure.title("TC-SQL-11 · Clasificación de huéspedes por gasto, con empates")
def test_guest_ranking(hotel):
    # Marta gasta 150,00, igual que Luis: comparten el segundo puesto
    hotel.execute("INSERT INTO booking VALUES (50, 3, 3, '2027-04-01', '2027-04-02', 'confirmed')")
    assert hotel.query("queries/guest_ranking.sql") == [
        (1, "Ana García", 60000),
        (2, "Luis Pérez", 15000),
        (2, "Marta Ruiz", 15000),
    ]
