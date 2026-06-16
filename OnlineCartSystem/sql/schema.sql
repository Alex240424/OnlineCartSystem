-- SQL Schema for Online Cart System with Admin
CREATE TABLE IF NOT EXISTS Users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'CUSTOMER') DEFAULT 'CUSTOMER',
    wallet_balance DECIMAL(10, 2) DEFAULT 10000.00
);

CREATE TABLE IF NOT EXISTS Products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS Carts (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS CartItems (
    cart_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    PRIMARY KEY (cart_id, product_id)
);

CREATE TABLE IF NOT EXISTS Orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS OrderItems (
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (order_id, product_id)
);

-- =========================================
-- FOREIGN KEY CONSTRAINTS
-- =========================================

ALTER TABLE Carts ADD CONSTRAINT fk_carts_users FOREIGN KEY (user_id) REFERENCES Users(id) ON DELETE CASCADE;

ALTER TABLE CartItems ADD CONSTRAINT fk_cartitems_carts FOREIGN KEY (cart_id) REFERENCES Carts(id) ON DELETE CASCADE;
ALTER TABLE CartItems ADD CONSTRAINT fk_cartitems_products FOREIGN KEY (product_id) REFERENCES Products(id) ON DELETE CASCADE;

ALTER TABLE Orders ADD CONSTRAINT fk_orders_users FOREIGN KEY (user_id) REFERENCES Users(id) ON DELETE CASCADE;

ALTER TABLE OrderItems ADD CONSTRAINT fk_orderitems_orders FOREIGN KEY (order_id) REFERENCES Orders(id) ON DELETE CASCADE;
ALTER TABLE OrderItems ADD CONSTRAINT fk_orderitems_products FOREIGN KEY (product_id) REFERENCES Products(id);


-- Default Admin and Customer Data
INSERT IGNORE INTO Users (username, password, role) VALUES ('admin', 'admin123', 'ADMIN');
INSERT IGNORE INTO Users (username, password, role) VALUES ('john', 'john123', 'CUSTOMER');

-- Sample Products
INSERT IGNORE INTO Products (name, price, stock) VALUES ('Laptop', 999.99, 10);
INSERT IGNORE INTO Products (name, price, stock) VALUES ('Smartphone', 499.99, 20);
