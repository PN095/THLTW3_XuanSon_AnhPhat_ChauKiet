# Car Dealership Microservices

Project API quản lý showroom ô tô Đức, dùng Spring Boot, Java 21, Maven và MySQL. Không có giao
diện web bán hàng; kiểm thử chức năng bằng Postman.

## Cây thư mục

```text
product-service/         # Lab 1: danh mục và xe
order-service/           # Lab 1: đơn hàng, gọi Product/User, phát sự kiện RabbitMQ
user-service/            # Lab 2: khách hàng, nhận thông báo RabbitMQ
database/
  car_db/                 # MySQL database và SQL khởi tạo
    order/                 # orders, order_items
    products/              # categories, products
    user/                  # users
pom.xml                  # Maven parent, build cả ba service
```

Trong Java, `vn/edu` là namespace theo quy ước reverse-domain (Việt Nam/giáo dục), không
phải thư mục service thừa. Package Product/Order là `vn.edu.lab1`; User Service là
`vn.edu.lab2.user`.

## MySQL database

Database tên `car_db`, có các bảng được phân theo service:

| Nhánh | Các bảng | Ví dụ |
|---|---|---|
| `products` | `categories`, `products` | 5 xe Porsche, BMW, Audi, Mercedes-Benz |
| `order` | `orders`, `order_items` | 5 đơn mẫu |
| `user` | `users` | 5 khách hàng mẫu |

Schema và dữ liệu mẫu được định nghĩa trong từng thư mục con của `database/car_db`. Mỗi service
chạy SQL khởi tạo khi khởi động; Hibernate cũng cập nhật bảng theo entity. Hiện ba service dùng
cùng schema `car_db` theo yêu cầu của bài. Trong triển khai microservices thực tế, nên tách
database/schema riêng cho từng service.

Máy hiện có MariaDB của XAMPP tại `localhost:3306`; cấu hình mặc định dùng `root` không mật khẩu.
Nếu tài khoản MySQL của bạn khác, đặt biến môi trường `DB_USERNAME` và `DB_PASSWORD` trước khi
chạy service; không ghi mật khẩu vào mã nguồn.

## Chạy lần đầu

Cần JDK 21, Maven 3.9+, MySQL trên `localhost:3306` và RabbitMQ trên `localhost:5672`. Mở ba
terminal tại thư mục gốc project (`D:\lab1`) và chạy mỗi lệnh ở một terminal:

```powershell
mvn -pl product-service spring-boot:run
```

```powershell
mvn -pl user-service spring-boot:run
```

```powershell
mvn -pl order-service spring-boot:run
```

Nếu database `car_db` chưa tồn tại, URL JDBC tự tạo database. Các script tạo bảng và thêm 5 mẫu
cho mỗi service. Chạy `database/car_db/00-create-database.sql` trước nếu tài khoản MySQL không
có quyền tạo database.

Mẫu dữ liệu: xe Porsche 911 Carrera, BMW 320i M Sport, Audi A6 45 TFSI,
Mercedes-Benz C 200 Avantgarde, BMW X5 xDrive40i; khách Nguyen An, Tran Binh, Le Chi,
Pham Dung, Hoang Giang; 5 đơn mẫu tương ứng các khách và xe trên.

## API kiểm thử

Product Service (`8081`):

- `GET http://localhost:8081/api/products`
- `GET http://localhost:8081/api/products/1`
- `GET http://localhost:8081/api/categories`

User Service (`8083`):

- `GET http://localhost:8083/api/users/1`
- `POST http://localhost:8083/api/users`

Order Service (`8082`):

- `POST http://localhost:8082/api/orders`
- `GET http://localhost:8082/api/orders`
- `GET http://localhost:8082/api/orders/{id}`

Tạo đơn bằng `POST http://localhost:8082/api/orders`, header `Content-Type: application/json`:

```json
{
  "userId": 1,
  "items": [
    { "productId": 2, "quantity": 1 },
    { "productId": 4, "quantity": 1 }
  ]
}
```

Order Service đồng bộ gọi User Service và Product Service để xác minh dữ liệu, lấy giá và tính
tổng tiền. Sau khi lưu đơn và transaction commit, Order Service phát sự kiện `order.created`
qua RabbitMQ. User Service nhận sự kiện và ghi log thông báo không đồng bộ. Xem log ở terminal
User Service.

Hai xe mẫu trong JSON là BMW 320i M Sport và Mercedes-Benz C 200 Avantgarde; tổng dự kiến
`3,688,000,000`.

## Chạy test

Tại thư mục gốc:

```powershell
mvn test
```
