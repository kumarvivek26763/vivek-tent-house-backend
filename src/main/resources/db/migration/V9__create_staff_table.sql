CREATE TABLE staff (
    id BIGINT NOT NULL AUTO_INCREMENT,
    employee_code VARCHAR(30) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(150),
    address TEXT,
    designation VARCHAR(100) NOT NULL,
    joining_date DATE NOT NULL,
    employment_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    salary DECIMAL(10, 2),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_staff_employee_code (employee_code),
    UNIQUE KEY uk_staff_phone (phone),
    UNIQUE KEY uk_staff_email (email),
    INDEX idx_staff_full_name (full_name),
    INDEX idx_staff_designation (designation),
    INDEX idx_staff_employment_status (employment_status),
    CONSTRAINT chk_staff_salary CHECK (salary IS NULL OR salary >= 0)
);
