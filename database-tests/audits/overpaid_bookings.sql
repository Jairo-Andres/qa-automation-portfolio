-- Reservas en las que se ha cobrado más que el importe total.
SELECT t.booking_id, SUM(p.amount_cents) - t.total_cents AS excess_cents
FROM booking_total t
JOIN payment p ON p.booking_id = t.booking_id
GROUP BY t.booking_id, t.total_cents
HAVING SUM(p.amount_cents) > t.total_cents
ORDER BY t.booking_id;
