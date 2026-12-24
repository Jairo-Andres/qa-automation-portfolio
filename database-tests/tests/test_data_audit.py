"""Las consultas de auditoría encuentran los errores de unos datos importados, y solo esos."""
import allure
import pytest

pytestmark = allure.feature("Auditoría de datos")

AUDITS = {
    "duplicate_emails": [("ana@example.com", 2)],
    "orphan_bookings": [(13,), (16,)],
    "dates_out_of_order": [(14,), (17,)],
    "overlapping_bookings": [(10, 11)],
    "overpaid_bookings": [(15, 15000)],
}


@allure.title("TC-SQL-12 · La auditoría encuentra los errores importados")
@pytest.mark.parametrize("audit, expected", AUDITS.items(), ids=AUDITS.keys())
def test_audit_finds_the_errors(legacy, audit, expected):
    assert legacy.query(f"audits/{audit}.sql") == expected


@allure.title("TC-SQL-13 · La auditoría no da falsos avisos con datos correctos")
@pytest.mark.parametrize("audit", AUDITS)
def test_audit_is_silent_on_clean_data(hotel, audit):
    assert hotel.query(f"audits/{audit}.sql") == []
