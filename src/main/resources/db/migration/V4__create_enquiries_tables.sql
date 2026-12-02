CREATE TABLE enquiries (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          customer_id BIGINT,
                          customer_name VARCHAR(100) NOT NULL,
                          customer_phone VARCHAR(15) NOT NULL,
                          customer_email VARCHAR(150),
                          event_type VARCHAR(100) NOT NULL,
                          event_date DATE NOT NULL,
                          event_location VARCHAR(255) NOT NULL,
                          message TEXT,
                          status VARCHAR(30) NOT NULL,
                          created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,

                          PRIMARY KEY (id),
                          INDEX idx_enquiries_customer_id (customer_id),
                          INDEX idx_enquiries_status (status),
                          INDEX idx_enquiries_event_date (event_date),
                          CONSTRAINT fk_enquiries_customer
                              FOREIGN KEY (customer_id) REFERENCES customers (id)
                              ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE TABLE enquiry_services (
                          enquiry_id BIGINT NOT NULL,
                          service_id BIGINT NOT NULL,

                          PRIMARY KEY (enquiry_id, service_id),
                          INDEX idx_enquiry_services_service_id (service_id),
                          CONSTRAINT fk_enquiry_services_enquiry
                              FOREIGN KEY (enquiry_id) REFERENCES enquiries (id)
                              ON DELETE CASCADE ON UPDATE CASCADE,
                          CONSTRAINT fk_enquiry_services_service
                              FOREIGN KEY (service_id) REFERENCES services (id)
                              ON DELETE CASCADE ON UPDATE CASCADE
);
