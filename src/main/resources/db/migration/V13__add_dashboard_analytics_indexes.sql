CREATE INDEX idx_customers_created_at ON customers (created_at);
CREATE INDEX idx_bookings_created_at ON bookings (created_at);
CREATE INDEX idx_bookings_status_event_date ON bookings (status, event_date);
CREATE INDEX idx_enquiries_created_at ON enquiries (created_at);
CREATE INDEX idx_payments_status_date ON payments (payment_status, payment_date);
CREATE INDEX idx_expenses_created_at ON expenses (created_at);
CREATE INDEX idx_expenses_status_date ON expenses (payment_status, expense_date);
CREATE INDEX idx_invoices_created_at ON invoices (created_at);
