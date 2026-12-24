-- Reservas confirmadas e importe por tipo de habitación, incluidos los tipos sin reservas.
SELECT r.type,
       COUNT(b.id)                     AS bookings,
       COALESCE(SUM(t.total_cents), 0) AS revenue_cents
FROM room r
LEFT JOIN booking b       ON b.room_id = r.id AND b.status = 'confirmed'
LEFT JOIN booking_total t ON t.booking_id = b.id
GROUP BY r.type
ORDER BY revenue_cents DESC, r.type;
