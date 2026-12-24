-- Una habitación no puede tener dos reservas confirmadas que se solapen.
-- '[)' excluye el día de salida: otra persona puede entrar ese mismo día.
CREATE EXTENSION IF NOT EXISTS btree_gist WITH SCHEMA public;
ALTER TABLE booking ADD CONSTRAINT booking_no_overlap
    EXCLUDE USING gist (room_id WITH =, daterange(check_in, check_out, '[)') WITH &&)
    WHERE (status = 'confirmed');
