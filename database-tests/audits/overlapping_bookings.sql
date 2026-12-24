-- Parejas de reservas confirmadas de la misma habitación que se solapan.
SELECT a.id AS first_id, b.id AS second_id
FROM booking a
JOIN booking b ON b.room_id = a.room_id AND b.id > a.id
              AND a.check_in < b.check_out AND b.check_in < a.check_out
WHERE a.status = 'confirmed' AND b.status = 'confirmed'
ORDER BY a.id, b.id;
