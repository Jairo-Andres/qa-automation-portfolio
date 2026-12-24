-- Reservas de un huésped o una habitación que no existen.
SELECT b.id
FROM booking b
LEFT JOIN guest g ON g.id = b.guest_id
LEFT JOIN room r  ON r.id = b.room_id
WHERE g.id IS NULL OR r.id IS NULL
ORDER BY b.id;
