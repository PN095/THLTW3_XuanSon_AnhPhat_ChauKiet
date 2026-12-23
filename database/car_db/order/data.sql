USE orders_db;
SET NAMES utf8mb4;

INSERT INTO orders (id, user_id, customer_name, customer_email, customer_phone, created_at, total) VALUES
    (1, 1, 'Nguyen An', 'an@example.com', '0900000001', CURRENT_TIMESTAMP(6), 9500000000),
    (2, 2, 'Tran Binh', 'binh@example.com', '0900000002', CURRENT_TIMESTAMP(6), 1899000000),
    (3, 3, 'Le Chi', 'chi@example.com', '0900000003', CURRENT_TIMESTAMP(6), 2799000000),
    (4, 4, 'Pham Dung', 'dung@example.com', '0900000004', CURRENT_TIMESTAMP(6), 1789000000),
    (5, 5, 'Hoang Giang', 'giang@example.com', '0900000005', CURRENT_TIMESTAMP(6), 4299000000)
ON DUPLICATE KEY UPDATE
    user_id = VALUES(user_id),
    customer_name = VALUES(customer_name),
    customer_email = VALUES(customer_email),
    customer_phone = VALUES(customer_phone),
    total = VALUES(total);

INSERT INTO order_items (id, product_id, product_sku, product_name, unit_price, quantity, order_id) VALUES
    (1, 1, 'POR-911-CAR', 'Porsche 911 Carrera', 9500000000, 1, 1),
    (2, 2, 'BMW-320I-M', 'BMW 320i M Sport', 1899000000, 1, 2),
    (3, 3, 'AUD-A6-45', 'Audi A6 45 TFSI', 2799000000, 1, 3),
    (4, 4, 'MB-C200-AV', 'Mercedes-Benz C 200 Avantgarde', 1789000000, 1, 4),
    (5, 5, 'BMW-X5-XDRIVE', 'BMW X5 xDrive40i', 4299000000, 1, 5)
ON DUPLICATE KEY UPDATE
    product_id = VALUES(product_id),
    product_sku = VALUES(product_sku),
    product_name = VALUES(product_name),
    unit_price = VALUES(unit_price),
    quantity = VALUES(quantity),
    order_id = VALUES(order_id);
