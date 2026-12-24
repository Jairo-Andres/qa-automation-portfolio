-- Noches e importe de cada reserva. Restar fechas es distinto en cada motor.
CREATE VIEW booking_total AS
SELECT b.id AS booking_id,
       b.check_out - b.check_in AS nights,
       (b.check_out - b.check_in) * r.price_cents AS total_cents
FROM booking b
JOIN room r ON r.id = b.room_id;
