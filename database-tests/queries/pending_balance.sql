-- Reservas confirmadas con dinero pendiente.
-- Los pagos se suman antes del JOIN: así una reserva pagada en varias partes no se cuenta varias veces.
SELECT t.booking_id,
       g.name                                       AS guest,
       t.total_cents - COALESCE(p.paid_cents, 0)    AS pending_cents
FROM booking_total t
JOIN booking b ON b.id = t.booking_id AND b.status = 'confirmed'
JOIN guest g   ON g.id = b.guest_id
LEFT JOIN (SELECT booking_id, SUM(amount_cents) AS paid_cents FROM payment GROUP BY booking_id) p
       ON p.booking_id = t.booking_id
WHERE t.total_cents > COALESCE(p.paid_cents, 0)
ORDER BY t.booking_id;
