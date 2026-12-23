USE products_db;
SET NAMES utf8mb4;

INSERT INTO categories (id, name, description) VALUES
    (1, 'Porsche', 'Xe thể thao hạng sang Porsche'),
    (2, 'BMW', 'Xe sang thể thao BMW'),
    (3, 'Audi', 'Xe sang công nghệ Đức Audi'),
    (4, 'Mercedes-Benz', 'Xe sang Mercedes-Benz')
ON DUPLICATE KEY UPDATE name = VALUES(name), description = VALUES(description);

INSERT INTO products (id, sku, name, description, price, stock, category_id) VALUES
    (1, 'POR-911-CAR', 'Porsche 911 Carrera', 'Coupe thể thao, động cơ boxer tăng áp.', 9500000000, 2, 1),
    (2, 'BMW-320I-M', 'BMW 320i M Sport', 'Sedan thể thao, động cơ TwinPower Turbo.', 1899000000, 4, 2),
    (3, 'AUD-A6-45', 'Audi A6 45 TFSI', 'Sedan hạng sang, động cơ 2.0L tăng áp.', 2799000000, 3, 3),
    (4, 'MB-C200-AV', 'Mercedes-Benz C 200 Avantgarde', 'Sedan hạng sang, động cơ 1.5L tăng áp.', 1789000000, 5, 4),
    (5, 'BMW-X5-XDRIVE', 'BMW X5 xDrive40i', 'SUV hạng sang, động cơ 3.0L TwinPower Turbo.', 4299000000, 2, 2)
ON DUPLICATE KEY UPDATE
    sku = VALUES(sku),
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    stock = VALUES(stock),
    category_id = VALUES(category_id);
