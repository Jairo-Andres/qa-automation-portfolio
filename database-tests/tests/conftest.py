import os

import allure
import pytest

from database import Database, open_database

DATABASE_URL = os.environ.get("DATABASE_URL")


def pytest_report_header():
    return f"base de datos: {'PostgreSQL' if DATABASE_URL else 'SQLite en memoria'}"


@pytest.fixture(autouse=True)
def allure_labels():
    allure.dynamic.epic("Base de datos · SQL")
    allure.dynamic.label("owner", "Jairo Sierra")


@pytest.fixture
def hotel():
    """Base con todas las restricciones y datos correctos."""
    with open_database(DATABASE_URL) as db:
        db.script("schema/tables.sql")
        db.script(f"schema/{db.engine}/overlap_rule.sql")
        db.script(f"schema/{db.engine}/views.sql")
        db.script("data/hotel.sql")
        yield db


@pytest.fixture
def legacy() -> Database:
    """Base sin restricciones, con los errores de un sistema antiguo."""
    with open_database(DATABASE_URL) as db:
        db.script("schema/legacy_tables.sql")
        db.script(f"schema/{db.engine}/views.sql")
        db.script("data/legacy_import.sql")
        yield db
