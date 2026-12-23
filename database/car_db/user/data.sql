USE users_db;
SET NAMES utf8mb4;

INSERT INTO users (id, full_name, email, phone) VALUES
    (1, 'Nguyen An', 'an@example.com', '0900000001'),
    (2, 'Tran Binh', 'binh@example.com', '0900000002'),
    (3, 'Le Chi', 'chi@example.com', '0900000003'),
    (4, 'Pham Dung', 'dung@example.com', '0900000004'),
    (5, 'Hoang Giang', 'giang@example.com', '0900000005')
ON DUPLICATE KEY UPDATE
    full_name = VALUES(full_name),
    email = VALUES(email),
    phone = VALUES(phone);
