-- CourierFlow Database Schema (MySQL 8.0 / H2 Compatible)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS shipments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tracking_number VARCHAR(50) NOT NULL UNIQUE,
    customer_id INT NOT NULL,
    sender_name VARCHAR(100) NOT NULL,
    sender_phone VARCHAR(20) NOT NULL,
    sender_address VARCHAR(255) NOT NULL,
    receiver_name VARCHAR(100) NOT NULL,
    receiver_phone VARCHAR(20) NOT NULL,
    receiver_address VARCHAR(255) NOT NULL,
    package_weight DOUBLE NOT NULL,
    package_type VARCHAR(50) NOT NULL,
    delivery_type VARCHAR(50) NOT NULL,
    delivery_cost DOUBLE NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    shipment_id INT NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    amount DOUBLE NOT NULL,
    status VARCHAR(50) NOT NULL,
    transaction_reference VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (shipment_id) REFERENCES shipments(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    shipment_id INT NOT NULL,
    user_id INT NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    channel VARCHAR(50) NOT NULL DEFAULT 'APP',
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (shipment_id) REFERENCES shipments(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS shipment_history (
    id INT AUTO_INCREMENT PRIMARY KEY,
    shipment_id INT NOT NULL,
    old_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    changed_by INT,
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (shipment_id) REFERENCES shipments(id) ON DELETE CASCADE,
    FOREIGN KEY (changed_by) REFERENCES users(id) ON DELETE SET NULL
);

-- Seed Data
INSERT INTO users (id, name, email, password, phone, role) VALUES
(1, 'Rahul Sharma', 'rahul@example.com', 'password123', '+91 9876543210', 'CUSTOMER'),
(2, 'CourierFlow Admin', 'admin@courierflow.com', 'admin123', '+91 9123456780', 'ADMIN')
ON DUPLICATE KEY UPDATE name=VALUES(name);

INSERT INTO shipments (id, tracking_number, customer_id, sender_name, sender_phone, sender_address, receiver_name, receiver_phone, receiver_address, package_weight, package_type, delivery_type, delivery_cost, status) VALUES
(1, 'CF100052', 1, 'Rahul Sharma', '+91 9876543210', 'Nagpur, MH', 'Aman Verma', '+91 9811223344', 'Ahmedabad, GJ', 4.5, 'Electronics', 'EXPRESS', 520.0, 'IN_TRANSIT')
ON DUPLICATE KEY UPDATE tracking_number=VALUES(tracking_number);

INSERT INTO payments (id, shipment_id, payment_method, amount, status, transaction_reference) VALUES
(1, 1, 'UPI', 520.0, 'SUCCESS', 'TXN-UPI-CF100052')
ON DUPLICATE KEY UPDATE transaction_reference=VALUES(transaction_reference);

INSERT INTO notifications (id, shipment_id, user_id, message, notification_type, channel, is_read) VALUES
(1, 1, 1, 'Your shipment CF100052 is now IN_TRANSIT from Nagpur to Ahmedabad.', 'Shipment Update', 'APP', FALSE)
ON DUPLICATE KEY UPDATE message=VALUES(message);

INSERT INTO shipment_history (id, shipment_id, old_status, new_status, changed_by) VALUES
(1, 1, 'CREATED', 'PAYMENT_PENDING', 1),
(2, 1, 'PAYMENT_PENDING', 'PAID', 1),
(3, 1, 'PAID', 'CONFIRMED', 2),
(4, 1, 'CONFIRMED', 'ASSIGNED', 2),
(5, 1, 'ASSIGNED', 'PICKED_UP', 2),
(6, 1, 'PICKED_UP', 'IN_TRANSIT', 2)
ON DUPLICATE KEY UPDATE new_status=VALUES(new_status);
