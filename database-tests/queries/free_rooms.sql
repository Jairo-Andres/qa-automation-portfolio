-- Habitaciones libres entre :check_in y :check_out.
SELECT r.number
FROM room r
WHERE NOT EXISTS (
    SELECT 1 FROM booking b
    WHERE b.room_id = r.id AND b.status = 'confirmed'
      AND b.check_in < :check_out AND b.check_out > :check_in)
ORDER BY r.number;
