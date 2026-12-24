-- Huéspedes ordenados por lo que han gastado en reservas confirmadas.
SELECT RANK() OVER (ORDER BY SUM(t.total_cents) DESC) AS position,
       g.name                                         AS guest,
       SUM(t.total_cents)                             AS spent_cents
FROM guest g
JOIN booking b       ON b.guest_id = g.id AND b.status = 'confirmed'
JOIN booking_total t ON t.booking_id = b.id
GROUP BY g.id, g.name
ORDER BY position, g.name;
