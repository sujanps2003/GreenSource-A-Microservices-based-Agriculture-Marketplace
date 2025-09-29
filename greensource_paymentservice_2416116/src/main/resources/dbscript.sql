-- Create the payments table
CREATE TABLE payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    transaction_date TIMESTAMP NOT NULL,
    INDEX (order_id), -- Adding an index on order_id for faster lookups
    INDEX (status),   -- Adding an index on status for faster lookups
    INDEX (payment_method) -- Adding an index on payment_method for faster lookups
);

-- Sample data for testing
-- Payment 1: Successful credit card payment for Order 1
INSERT INTO payments (order_id, amount, payment_method, status, transaction_date)
VALUES (1, 130.00, 'CREDIT_CARD', 'COMPLETED', '2025-01-15 10:35:00');

-- Payment 2: Failed PayPal payment for Order 2
INSERT INTO payments (order_id, amount, payment_method, status, transaction_date)
VALUES (2, 45.00, 'PAYPAL', 'FAILED', '2025-01-15 11:20:00');

-- Payment 3: Pending bank transfer for Order 3
INSERT INTO payments (order_id, amount, payment_method, status, transaction_date)
VALUES (3, 80.00, 'BANK_TRANSFER', 'PENDING', '2025-01-15 12:15:00');

-- Payment 4: Refunded payment for Order 4
INSERT INTO payments (order_id, amount, payment_method, status, transaction_date)
VALUES (4, 200.00, 'DEBIT_CARD', 'REFUNDED', '2025-01-14 14:30:00');

-- Payment 5: Processing payment for Order 5
INSERT INTO payments (order_id, amount, payment_method, status, transaction_date)
VALUES (5, 75.50, 'CREDIT_CARD', 'PROCESSING', '2025-01-15 13:45:00');
