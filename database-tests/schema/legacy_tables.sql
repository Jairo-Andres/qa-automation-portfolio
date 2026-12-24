-- Las mismas tablas sin restricciones, como las de un sistema antiguo antes de migrarlo.
CREATE TABLE guest   (id INTEGER, name VARCHAR(80), email VARCHAR(120));
CREATE TABLE room    (id INTEGER, number VARCHAR(10), type VARCHAR(10), price_cents INTEGER);
CREATE TABLE booking (id INTEGER, guest_id INTEGER, room_id INTEGER, check_in DATE, check_out DATE, status VARCHAR(10));
CREATE TABLE payment (id INTEGER, booking_id INTEGER, amount_cents INTEGER);
