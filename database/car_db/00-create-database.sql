CREATE DATABASE IF NOT EXISTS products_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS users_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS orders_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'product_app'@'%' IDENTIFIED BY 'product_pass';
CREATE USER IF NOT EXISTS 'user_app'@'%' IDENTIFIED BY 'user_pass';
CREATE USER IF NOT EXISTS 'order_app'@'%' IDENTIFIED BY 'order_pass';

GRANT ALL PRIVILEGES ON products_db.* TO 'product_app'@'%';
GRANT ALL PRIVILEGES ON users_db.* TO 'user_app'@'%';
GRANT ALL PRIVILEGES ON orders_db.* TO 'order_app'@'%';
