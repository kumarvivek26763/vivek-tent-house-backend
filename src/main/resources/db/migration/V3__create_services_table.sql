CREATE TABLE services (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          name VARCHAR(150) NOT NULL,
                          description TEXT,
                          base_price DECIMAL(12,2) NOT NULL,
                          category VARCHAR(100) NOT NULL,
                          active BOOLEAN NOT NULL,
                          image_url VARCHAR(500),
                          created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,

                          PRIMARY KEY (id),
                          INDEX idx_services_category (category)
);
