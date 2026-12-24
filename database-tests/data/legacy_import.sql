-- Datos de un sistema antiguo, con errores de cada tipo.
INSERT INTO guest (id, name, email) VALUES
    (1, 'Ana García', 'ana@example.com'),
    (2, 'Ana G.',     'ANA@example.com'),    -- mismo correo con otras mayúsculas
    (3, 'Luis Pérez', 'luis@example.com');

INSERT INTO room (id, number, type, price_cents) VALUES
    (1, '101', 'Single', 10000),
    (2, '102', 'Double', 15000);

INSERT INTO booking (id, guest_id, room_id, check_in, check_out, status) VALUES
    (10, 1,  1, '2027-05-01', '2027-05-05', 'confirmed'),
    (11, 3,  1, '2027-05-04', '2027-05-06', 'confirmed'),   -- se solapa con la 10
    (12, 3,  1, '2027-05-06', '2027-05-07', 'confirmed'),   -- correcta: entra el día que sale la 11
    (13, 99, 2, '2027-05-01', '2027-05-02', 'confirmed'),   -- el huésped 99 no existe
    (14, 1,  2, '2027-06-10', '2027-06-08', 'confirmed'),   -- sale antes de entrar
    (15, 3,  2, '2027-07-01', '2027-07-02', 'confirmed'),
    (16, 1, 99, '2027-05-01', '2027-05-02', 'confirmed'),   -- la habitación 99 no existe
    (17, 1,  2, '2027-06-20', '2027-06-20', 'confirmed');   -- sale el mismo día que entra

INSERT INTO payment (id, booking_id, amount_cents) VALUES
    (1, 10, 40000),   -- correcto: 4 noches
    (2, 15, 15000),
    (3, 15, 15000);   -- cobrada dos veces
