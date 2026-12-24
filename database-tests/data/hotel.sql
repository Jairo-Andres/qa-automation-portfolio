INSERT INTO guest (id, name, email) VALUES
    (1, 'Ana García',  'ana@example.com'),
    (2, 'Luis Pérez',  'luis@example.com'),
    (3, 'Marta Ruiz',  'marta@example.com'),
    (4, 'Sin Reservas', 'nadie@example.com');

INSERT INTO room (id, number, type, price_cents) VALUES
    (1, '101', 'Single', 10000),
    (2, '102', 'Double', 15000),
    (3, '103', 'Double', 15000),
    (4, '201', 'Suite',  22500);

INSERT INTO booking (id, guest_id, room_id, check_in, check_out, status) VALUES
    (1, 1, 1, '2027-03-01', '2027-03-04', 'confirmed'),   -- 3 noches: 300,00
    (2, 1, 2, '2027-03-10', '2027-03-12', 'confirmed'),   -- 2 noches: 300,00
    (3, 2, 2, '2027-03-12', '2027-03-13', 'confirmed'),   -- 1 noche: 150,00, entra el día que sale la anterior
    (4, 3, 1, '2027-03-02', '2027-03-03', 'cancelled'),   -- cancelada: no ocupa ni se cobra
    (5, 3, 3, '2027-03-20', '2027-03-21', 'cancelled');

INSERT INTO payment (id, booking_id, amount_cents) VALUES
    (1, 1, 10000),
    (2, 1, 20000),   -- reserva 1 pagada en dos partes
    (3, 2, 10000);   -- reserva 2 pagada a medias
