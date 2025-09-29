-- Create Database
CREATE DATABASE IF NOT EXISTS greensource_productdb;
USE greensource_productdb;

-- Drop table if already exists
DROP TABLE IF EXISTS Products;

-- Create Products table
CREATE TABLE Products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    unit ENUM('DOZEN', 'LITRE', 'KILOGRAM', 'PIECE') NOT NULL,
    stock_quantity INT NOT NULL,
    expiry_date DATE,
    status ENUM('AVAILABLE', 'OUT_OF_STOCK', 'EXPIRED') DEFAULT 'AVAILABLE',
    farmer_id INT NOT NULL,
    category_name ENUM('VEGETABLE', 'FRUITS', 'GRAINS', 'DAIRY') NOT NULL
);

-- Insert sample data
INSERT INTO Products (product_name, description, price, unit, stock_quantity, expiry_date, status, farmer_id, category_name) VALUES
('Tomato', 'Fresh organic tomatoes', 40.00, 'KILOGRAM', 100, '2025-09-01', 'AVAILABLE', 1, 'VEGETABLE'),
('Apple', 'Red juicy apples', 150.00, 'DOZEN', 50, '2025-08-15', 'AVAILABLE', 2, 'FRUITS'),
('Wheat', 'High quality wheat grains', 25.00, 'KILOGRAM', 200, NULL, 'AVAILABLE', 3, 'GRAINS'),
('Milk', 'Fresh cow milk', 60.00, 'LITRE', 80, '2025-08-28', 'AVAILABLE', 4, 'DAIRY'),
('Banana', 'Sweet ripe bananas', 50.00, 'DOZEN', 70, '2025-08-30', 'AVAILABLE', 2, 'FRUITS'),
('Potato', 'Organic potatoes', 30.00, 'KILOGRAM', 120, '2025-09-10', 'AVAILABLE', 1, 'VEGETABLE');

select * from products;