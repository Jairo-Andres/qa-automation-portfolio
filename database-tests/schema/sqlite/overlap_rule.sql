-- Una habitación no puede tener dos reservas confirmadas que se solapen.
-- SQLite no tiene restricciones de exclusión, así que la regla se aplica con triggers.
CREATE TRIGGER booking_no_overlap_insert BEFORE INSERT ON booking
WHEN NEW.status = 'confirmed' AND EXISTS (
    SELECT 1 FROM booking b
    WHERE b.room_id = NEW.room_id AND b.status = 'confirmed'
      AND b.check_in < NEW.check_out AND b.check_out > NEW.check_in)
BEGIN SELECT RAISE(ABORT, 'booking_no_overlap'); END;

CREATE TRIGGER booking_no_overlap_update BEFORE UPDATE ON booking
WHEN NEW.status = 'confirmed' AND EXISTS (
    SELECT 1 FROM booking b
    WHERE b.id <> OLD.id AND b.room_id = NEW.room_id AND b.status = 'confirmed'
      AND b.check_in < NEW.check_out AND b.check_out > NEW.check_in)
BEGIN SELECT RAISE(ABORT, 'booking_no_overlap'); END;
