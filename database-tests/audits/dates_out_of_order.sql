-- Reservas en las que la salida no es posterior a la entrada.
SELECT id FROM booking WHERE check_out <= check_in ORDER BY id;
