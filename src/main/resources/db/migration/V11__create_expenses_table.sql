CREATE TABLE expenses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    category VARCHAR(50) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    expense_date DATE NOT NULL,
    payment_method VARCHAR(30),
    payment_status VARCHAR(30) NOT NULL,
    receipt_url VARCHAR(1000),
    booking_id BIGINT,
    notes TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    INDEX idx_expenses_category (category),
    INDEX idx_expenses_payment_status (payment_status),
    INDEX idx_expenses_payment_method (payment_method),
    INDEX idx_expenses_expense_date (expense_date),
    INDEX idx_expenses_booking_id (booking_id),
    INDEX idx_expenses_date_status (expense_date, payment_status),
    INDEX idx_expenses_category_date (category, expense_date),
    CONSTRAINT fk_expenses_booking
        FOREIGN KEY (booking_id) REFERENCES bookings (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_expenses_amount CHECK (amount > 0)
);