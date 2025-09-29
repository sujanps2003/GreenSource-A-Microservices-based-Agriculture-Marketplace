CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    order_date TIMESTAMP NOT NULL,
    order_status VARCHAR(50) NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    INDEX (user_id) -- Adding an index on user_id for faster lookups
);


CREATE TABLE order_item (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);


-- -----------------------------------------------------------------
-- Order 1: A currently placed order for User 101
-- -----------------------------------------------------------------
INSERT INTO orders (user_id, order_date, order_status, total_price)
VALUES (101, '2025-09-05 10:30:00', 'PLACED', 130.00);

-- Get the ID of the last inserted order
SET @last_order_id = LAST_INSERT_ID();

-- Items for Order 1
INSERT INTO order_item (order_id, product_id, quantity, price)
VALUES
    (@last_order_id, 1, 2, 50.00),  -- 2 units of product 1 at 50.00 each
    (@last_order_id, 5, 1, 30.00);  -- 1 unit of product 5 at 30.00 each

-- -----------------------------------------------------------------
-- Order 2: A completed order for User 102
-- -----------------------------------------------------------------
INSERT INTO orders (user_id, order_date, order_status, total_price)
VALUES (102, '2025-09-04 15:00:00', 'DELIVERED', 45.00);

SET @last_order_id = LAST_INSERT_ID();

-- Item for Order 2
INSERT INTO order_item (order_id, product_id, quantity, price)
VALUES
    (@last_order_id, 10, 1, 45.00); -- 1 unit of product 10 at 45.00

-- -----------------------------------------------------------------
-- Order 3: A cancelled order for User 101
-- -----------------------------------------------------------------
INSERT INTO orders (user_id, order_date, order_status, total_price)
VALUES (101, '2025-09-03 11:00:00', 'CANCELLED', 80.00);

SET @last_order_id = LAST_INSERT_ID();

-- Items for Order 3
INSERT INTO order_item (order_id, product_id, quantity, price)
VALUES
    (@last_order_id, 3, 5, 10.00),  -- 5 units of product 3 at 10.00 each
    (@last_order_id, 8, 2, 15.00);  -- 2 units of product 8 at 15.00 each
