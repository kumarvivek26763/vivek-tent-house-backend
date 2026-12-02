CREATE TABLE bookings (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          booking_number VARCHAR(30) NOT NULL,
                          enquiry_id BIGINT,
                          customer_id BIGINT NOT NULL,
                          event_type VARCHAR(100) NOT NULL,
                          event_date DATE NOT NULL,
                          event_location VARCHAR(255) NOT NULL,
                          total_amount DECIMAL(12,2) NOT NULL,
                          status VARCHAR(30) NOT NULL,
                          notes TEXT,
                          created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,

                          PRIMARY KEY (id),
                          UNIQUE KEY uk_bookings_booking_number (booking_number),
                          UNIQUE KEY uk_bookings_enquiry_id (enquiry_id),
                          INDEX idx_bookings_customer_id (customer_id),
                          INDEX idx_bookings_status (status),
                          INDEX idx_bookings_event_date (event_date),
                          CONSTRAINT fk_bookings_enquiry
                              FOREIGN KEY (enquiry_id) REFERENCES enquiries (id)
                              ON DELETE SET NULL ON UPDATE CASCADE,
                          CONSTRAINT fk_bookings_customer
                              FOREIGN KEY (customer_id) REFERENCES customers (id)
                              ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE booking_services (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          booking_id BIGINT NOT NULL,
                          service_id BIGINT NOT NULL,
                          agreed_price DECIMAL(12,2) NOT NULL,
                          quantity INT NOT NULL,
                          subtotal DECIMAL(12,2) NOT NULL,

                          PRIMARY KEY (id),
                          UNIQUE KEY uk_booking_services_booking_service (booking_id, service_id),
                          INDEX idx_booking_services_booking_id (booking_id),
                          INDEX idx_booking_services_service_id (service_id),
                          CONSTRAINT fk_booking_services_booking
                              FOREIGN KEY (booking_id) REFERENCES bookings (id)
                              ON DELETE CASCADE ON UPDATE CASCADE,
                          CONSTRAINT fk_booking_services_service
                              FOREIGN KEY (service_id) REFERENCES services (id)
                              ON DELETE RESTRICT ON UPDATE CASCADE
);
