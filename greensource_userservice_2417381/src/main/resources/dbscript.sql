CREATE DATABASE IF NOT EXISTS greensource_userdb;
USE greensource_userdb;

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL UNIQUE,
    address VARCHAR(255)
);

CREATE TABLE user_auth (
    auth_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('Farmer', 'Consumer', 'Admin') NOT NULL,
    status ENUM('Active', 'Inactive', 'Blocked') DEFAULT 'Active',
    CONSTRAINT fk_user_auth_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

INSERT INTO users (first_name, last_name, email, phone, address) VALUES
('Aarav', 'Sharma', 'aarav.sharma@example.com', '+91-9876543210', '123 MG Road, Bangalore, Karnataka, India'),
('Saanvi', 'Patel', 'saanvi.patel@example.com', '+91-9123456780', '45 Gandhi Street, Ahmedabad, Gujarat, India'),
('Rohan', 'Verma', 'rohan.verma@example.com', '+91-9988776655', '78 Park Street, Kolkata, West Bengal, India'),
('Diya', 'Singh', 'diya.singh@example.com', '+91-9112233445', '56 Civil Lines, Delhi, India'),
('Vihaan', 'Kumar', 'vihaan.kumar@example.com', '+91-9234567890', '89 MG Road, Mumbai, Maharashtra, India'),
('Aadya', 'Gupta', 'aadya.gupta@example.com', '+91-9345678901', '12 Sector 17, Chandigarh, India'),
('Kabir', 'Reddy', 'kabir.reddy@example.com', '+91-9456789012', '34 Himayat Nagar, Hyderabad, Telangana, India'),
('Mira', 'Iyer', 'mira.iyer@example.com', '+91-9567890123', '22 Ranganathan Street, Chennai, Tamil Nadu, India'),
('Shaurya', 'Mehta', 'shaurya.mehta@example.com', '+91-9678901234', '15 SV Road, Jaipur, Rajasthan, India'),
('Kavya', 'Nair', 'kavya.nair@example.com', '+91-9789012345', '67 MG Road, Kochi, Kerala, India');

INSERT INTO user_auth (user_id, username, password, role, status) VALUES
(1, 'aaravsharma', 'pass123', 'Consumer', 'Active'),
(2, 'saanvipatel', 'pass123', 'Consumer', 'Active'),
(3, 'rohanverma', 'pass123', 'Farmer', 'Active'),
(4, 'diyasingh', 'pass123', 'Consumer', 'Blocked'),
(5, 'vihaankumar', 'pass123', 'Farmer', 'Inactive'),
(6, 'aadyagupta', 'pass123', 'Consumer', 'Active'),
(7, 'kabirreddy', 'pass123', 'Admin', 'Active'),
(8, 'miraiyer', 'pass123', 'Consumer', 'Active'),
(9, 'shauryamehta', 'pass123', 'Farmer', 'Active'),
(10, 'kavyanair', 'pass123', 'Consumer', 'Inactive');

select * from users;
select * from user_auth;