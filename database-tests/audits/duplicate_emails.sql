-- Correos repetidos sin distinguir mayúsculas.
SELECT LOWER(email) AS email, COUNT(*) AS guests
FROM guest GROUP BY LOWER(email) HAVING COUNT(*) > 1;
