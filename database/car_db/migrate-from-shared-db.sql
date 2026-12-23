USE products_db;

DROP PROCEDURE IF EXISTS migrate_from_shared_car_db;
DELIMITER //
CREATE PROCEDURE migrate_from_shared_car_db()
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_schema = 'car_db' AND table_name = 'categories'
    ) AND NOT EXISTS (SELECT 1 FROM products_db.categories) THEN
        INSERT INTO products_db.categories (id, name, description)
        SELECT id, name, description FROM car_db.categories;
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_schema = 'car_db' AND table_name = 'products'
    ) AND NOT EXISTS (SELECT 1 FROM products_db.products) THEN
        INSERT INTO products_db.products
            (id, sku, name, description, price, stock, category_id)
        SELECT id, sku, name, description, price, stock, category_id
        FROM car_db.products;
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_schema = 'car_db' AND table_name = 'users'
    ) AND NOT EXISTS (SELECT 1 FROM users_db.users) THEN
        INSERT INTO users_db.users (id, full_name, email, phone)
        SELECT id, full_name, email, phone FROM car_db.users;
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_schema = 'car_db' AND table_name = 'orders'
    ) AND EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_schema = 'car_db' AND table_name = 'order_items'
    ) AND NOT EXISTS (SELECT 1 FROM orders_db.orders) THEN
        INSERT INTO orders_db.orders
            (id, user_id, customer_name, customer_email, customer_phone, created_at, total)
        SELECT id, user_id, customer_name, customer_email, customer_phone, created_at, total
        FROM car_db.orders;

        INSERT INTO orders_db.order_items
            (id, product_id, product_sku, product_name, unit_price, quantity, order_id)
        SELECT id, product_id, product_sku, product_name, unit_price, quantity, order_id
        FROM car_db.order_items;
    END IF;
END//
DELIMITER ;

CALL migrate_from_shared_car_db();
DROP PROCEDURE migrate_from_shared_car_db;
