USE tour_booking;

CREATE TABLE IF NOT EXISTS payments (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  booking_id      INT NOT NULL,
  method          VARCHAR(20) NOT NULL,
  amount          DECIMAL(10,2) NOT NULL,
  status          VARCHAR(20) NOT NULL,
  transaction_ref VARCHAR(30),
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings(id),
  CONSTRAINT chk_payments_method CHECK (method IN ('CARD', 'KBZPAY', 'WAVE')),
  CONSTRAINT chk_payments_status CHECK (status IN ('PAID', 'FAILED')),
  CONSTRAINT chk_payments_amount CHECK (amount >= 0)
);

CREATE INDEX idx_payments_booking ON payments(booking_id);

SHOW TABLES;
