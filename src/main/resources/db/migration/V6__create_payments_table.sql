CREATE TABLE payments (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          booking_id BIGINT NOT NULL,
                          amount DECIMAL(12,2) NOT NULL,
                          payment_type VARCHAR(30) NOT NULL,
                          payment_method VARCHAR(30) NOT NULL,
                          payment_status VARCHAR(30) NOT NULL,
                          transaction_reference VARCHAR(150),
                          notes TEXT,
                          payment_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,

                          PRIMARY KEY (id),
                          INDEX idx_payments_booking_id (booking_id),
                          INDEX idx_payments_payment_status (payment_status),
                          INDEX idx_payments_payment_date (payment_date),
                          CONSTRAINT fk_payments_booking
                              FOREIGN KEY (booking_id) REFERENCES bookings (id)
                              ON DELETE RESTRICT ON UPDATE CASCADE
);
