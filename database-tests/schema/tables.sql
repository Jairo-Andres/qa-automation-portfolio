-- Reservas de un hotel. Los importes se guardan en céntimos para evitar errores de redondeo.
CREATE TABLE guest (
    id    INTEGER PRIMARY KEY,
    name  VARCHAR(80)  NOT NULL CONSTRAINT guest_name_not_blank CHECK (TRIM(name) <> ''),
    email VARCHAR(120) NOT NULL
);
CREATE UNIQUE INDEX guest_email_unique ON guest (LOWER(email));

CREATE TABLE room (
    id          INTEGER PRIMARY KEY,
    number      VARCHAR(10) NOT NULL CONSTRAINT room_number_unique UNIQUE,
    type        VARCHAR(10) NOT NULL CONSTRAINT room_type_valid CHECK (type IN ('Single', 'Double', 'Suite')),
    price_cents INTEGER     NOT NULL CONSTRAINT room_price_positive CHECK (price_cents > 0)
);

CREATE TABLE booking (
    id        INTEGER PRIMARY KEY,
    guest_id  INTEGER     NOT NULL REFERENCES guest (id),
    room_id   INTEGER     NOT NULL REFERENCES room (id),
    check_in  DATE        NOT NULL,
    check_out DATE        NOT NULL,
    status    VARCHAR(10) NOT NULL CONSTRAINT booking_status_valid CHECK (status IN ('confirmed', 'cancelled')),
    CONSTRAINT booking_dates_in_order CHECK (check_out > check_in)
);

CREATE TABLE payment (
    id           INTEGER PRIMARY KEY,
    booking_id   INTEGER NOT NULL REFERENCES booking (id),
    amount_cents INTEGER NOT NULL CONSTRAINT payment_amount_positive CHECK (amount_cents > 0)
);
