"""Acceso mínimo a la base de datos, igual para SQLite y PostgreSQL."""
import re
import sqlite3
from contextlib import contextmanager
from datetime import date
from pathlib import Path

ROOT = Path(__file__).parent


class Database:
    def __init__(self, connection, engine: str):
        self.connection = connection
        self.engine = engine

    def script(self, path: str) -> None:
        """Ejecuta un archivo .sql completo, con varias sentencias."""
        sql = (ROOT / path).read_text(encoding="utf-8")
        if self.engine == "sqlite":
            self.connection.executescript(sql)
        else:
            self.connection.execute(sql)

    def execute(self, sql: str, **params):
        if self.engine == "postgresql" and params:
            sql = re.sub(r"(?<!:):(\w+)", r"%(\1)s", sql)   # :nombre -> %(nombre)s
        return self.connection.execute(sql, params or ({} if self.engine == "sqlite" else None))

    def query(self, sql: str, **params) -> list[tuple]:
        """Filas del resultado. `sql` puede ser una consulta o la ruta de un archivo .sql."""
        if sql.endswith(".sql"):
            sql = (ROOT / sql).read_text(encoding="utf-8")
        rows = self.execute(sql, **params).fetchall()
        return [tuple(v.isoformat() if isinstance(v, date) else v for v in row) for row in rows]

    @contextmanager
    def transaction(self):
        """Todo o nada: si algo falla dentro del bloque, se deshace entero."""
        self.connection.execute("SAVEPOINT step")
        try:
            yield
        except Exception:
            self.connection.execute("ROLLBACK TO SAVEPOINT step")
            raise
        finally:
            self.connection.execute("RELEASE SAVEPOINT step")


@contextmanager
def open_database(url: str | None):
    """Base vacía para un test. Sin `url` usa SQLite en memoria; con ella, PostgreSQL."""
    if not url:
        connection = sqlite3.connect(":memory:", isolation_level=None)
        connection.execute("PRAGMA foreign_keys = ON")   # SQLite no las comprueba por defecto
        try:
            yield Database(connection, "sqlite")
        finally:
            connection.close()
        return

    import psycopg

    connection = psycopg.connect(url)
    try:
        # Un esquema propio dentro de una transacción que nunca se confirma: no deja rastro
        connection.execute("CREATE SCHEMA hotel_test")
        connection.execute("SET LOCAL search_path TO hotel_test, public")
        yield Database(connection, "postgresql")
    finally:
        connection.rollback()
        connection.close()
