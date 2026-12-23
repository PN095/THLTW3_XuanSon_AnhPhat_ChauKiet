# Car Dealership Microservices

Project API quản lý showroom ô tô Đức, dùng Spring Boot, Java 21, Maven và MySQL. Client gọi
các API nghiệp vụ qua API Gateway; kiểm thử thủ công bằng Postman.

## Ảnh báo cáo — bấm để mở nhanh

- <mark style="background-color:#b7f7c1;color:#124322">CHỤP 1 · Cây thư mục</mark> — mở [thư mục project](.) trong VS Code Explorer, bung các service.
- <mark style="background-color:#b7f7c1;color:#124322">CHỤP 2 · Sơ đồ luồng</mark> — tới [sơ đồ request](#so-do-luong-request) rồi mở Markdown Preview.
- <mark style="background-color:#b7f7c1;color:#124322">CHỤP 3 · Công nghệ/cấu hình</mark> — mở [Gateway pom.xml](api-gateway/pom.xml), [Gateway properties](api-gateway/src/main/resources/application.properties) và [compose.yaml](compose.yaml).
- <mark style="background-color:#b7f7c1;color:#124322">CHỤP 4 · Stack chạy</mark> — tới [các bước chạy và kiểm tra](#eureka-va-docker-compose), chụp `docker compose ps`.
- <mark style="background-color:#b7f7c1;color:#124322">CHỤP 5 · Postman</mark> — tới [kiểm thử API](#kiem-thu-bang-postman-va-loi-dich-vu): request thành công, tạo đơn, rồi lỗi 404/503 và phục hồi.

## Cây thư mục

```text
product-service/         # Lab 1: danh mục và xe
order-service/           # Lab 1: đơn hàng, gọi Product/User, phát sự kiện RabbitMQ
user-service/            # Lab 2: khách hàng, nhận thông báo RabbitMQ
eureka-server/            # Service registry
api-gateway/              # Client entry point and Eureka/LoadBalancer routes
database/
  car_db/                 # SQL khởi tạo các database riêng theo service
    order/                 # orders, order_items
    products/              # categories, products
    user/                  # users
compose.yaml              # MySQL, RabbitMQ, Eureka, Gateway và các microservice
pom.xml                  # Maven parent and Spring Cloud dependency management
```

## API Gateway: lựa chọn và tài liệu

- Dự án dùng **Spring Boot 3.4.4** và **Spring Cloud 2024.0.0** (`spring-cloud.version` ở root
  `pom.xml`). Spring Cloud Gateway thuộc dòng **4.2.x**, tương thích với Spring Boot 3.4.
- Gateway dùng dependency `org.springframework.cloud:spring-cloud-starter-gateway` cùng
  `spring-cloud-starter-netflix-eureka-client` và
  `spring-cloud-starter-loadbalancer`; version được quản lý bởi Spring Cloud BOM ở root.
- Chọn **WebFlux** vì Spring Cloud Gateway reactive chạy trên WebFlux/Reactor Netty. Gateway
  không dùng Spring MVC/Servlet và không thêm `spring-boot-starter-web` vào module này.
- `Path` predicate chọn route theo URL. `Method` predicate giới hạn method được chấp nhận:
  products/users/orders cho GET và POST; categories chỉ GET.
- `AddResponseHeader` filter thêm `X-Gateway-Route` để nhìn thấy service route trong Postman.
  Backend đã có prefix `/api`, nên Gateway giữ nguyên đường dẫn thay vì rewrite.
- `lb://PRODUCT-SERVICE`, `lb://USER-SERVICE`, `lb://ORDER-SERVICE` yêu cầu Spring Cloud
  LoadBalancer tìm các instance từ Eureka và chọn instance để forward.

Tài liệu Spring chính thức đã dùng để chọn cấu hình:

- [Spring Cloud 2024.0 release train](https://spring.io/projects/spring-cloud#overview)
- [Spring Cloud Gateway 4.2 — starter/WebFlux](https://docs.spring.io/spring-cloud-gateway/reference/4.2/spring-cloud-gateway/starter.html)
- [Gateway Route Predicate Factories](https://docs.spring.io/spring-cloud-gateway/reference/4.2/spring-cloud-gateway/request-predicates-factories.html)
- [Gateway AddResponseHeader Filter](https://docs.spring.io/spring-cloud-gateway/reference/4.2/spring-cloud-gateway/gatewayfilter-factories/addresponseheader-factory.html)
- [Spring Cloud LoadBalancer](https://docs.spring.io/spring-cloud-commons/reference/4.2/spring-cloud-commons/loadbalancer.html)

Trong Java, `vn/edu` là namespace theo quy ước reverse-domain (Việt Nam/giáo dục), không
phải thư mục service thừa. Package Product/Order là `vn.edu.lab1`; User Service là
`vn.edu.lab2.user`.

## Database per Service

MySQL quản lý ba database độc lập, mỗi service dùng một tài khoản chỉ có quyền trên database của mình:

| Service | Database / tài khoản | Các bảng |
|---|---|---|
| Product Service | `products_db` / `product_app` | `categories`, `products` |
| User Service | `users_db` / `user_app` | `users` |
| Order Service | `orders_db` / `order_app` | `orders`, `order_items` |

Schema và dữ liệu mẫu được định nghĩa trong `database/car_db`. Bản thân service chỉ có quyền
trên database riêng; không có khóa ngoại hoặc JOIN tới dữ liệu thuộc service khác. Quan hệ
`orders` → `order_items` và `products` → `categories` là quan hệ nội bộ của từng service.
Order chỉ lưu `userId`, `productId` cùng snapshot tên khách hàng, tên/SKU sản phẩm và đơn giá
tại thời điểm đặt hàng. Tổng tiền và lịch sử được đọc từ dữ liệu Order đã lưu, không gọi Product
hoặc User Service khi xem đơn.

Thông tin `product_pass`, `user_pass`, `order_pass` trong Compose/SQL chỉ dành cho môi trường
lab. Mỗi service phải dùng credentials đúng cặp database; thay đổi mật khẩu cần đồng bộ trong
`database/car_db/00-create-database.sql` và `compose.yaml`.
Compose chạy `database-init` để áp dụng schema, tạo quyền và di chuyển dữ liệu cũ từ `car_db`
nếu tồn tại; bước sao chép chỉ nạp vào database đích đang trống và có thể chạy lặp lại an toàn.

Khi chạy độc lập ngoài Compose, hãy chạy `database/car_db/00-create-database.sql` bằng tài khoản
quản trị MySQL trước để tạo các database và quyền service. Các thông tin mặc định trong file
properties chỉ phù hợp với cấu hình lab; đặt `DB_URL`, `DB_USERNAME` và `DB_PASSWORD` nếu bạn
dùng tài khoản/mật khẩu khác.

## Chạy lần đầu

Cách chạy đầy đủ được khuyến nghị là Docker Compose; Compose tự khởi động MySQL, RabbitMQ,
Eureka, các service và API Gateway theo thứ tự health check. Xem các lệnh triển khai bên dưới.
Client gọi API qua `http://localhost:8080`; không gọi trực tiếp các backend.

Mẫu dữ liệu: xe Porsche 911 Carrera, BMW 320i M Sport, Audi A6 45 TFSI,
Mercedes-Benz C 200 Avantgarde, BMW X5 xDrive40i; khách Nguyen An, Tran Binh, Le Chi,
Pham Dung, Hoang Giang; 5 đơn mẫu tương ứng các khách và xe trên.

## API kiểm thử

Client gọi API qua API Gateway (`8080`):

- `GET http://localhost:8080/api/products`
- `GET http://localhost:8080/api/products/1`
- `GET http://localhost:8080/api/categories`

- `GET http://localhost:8080/api/users/1`
- `POST http://localhost:8080/api/users`

- `POST http://localhost:8080/api/orders`
- `GET http://localhost:8080/api/orders`
- `GET http://localhost:8080/api/orders/{id}`

Tạo đơn bằng `POST http://localhost:8080/api/orders`, header `Content-Type: application/json`:

```json
{
  "userId": 1,
  "items": [
    { "productId": 2, "quantity": 1 },
    { "productId": 4, "quantity": 1 }
  ]
}
```

Order Service đồng bộ gọi User Service và Product Service để xác minh dữ liệu, lấy giá và tên
snapshot; tổng tiền tính từ đơn giá/quantity đã lưu. Sau khi lưu đơn và transaction commit,
Order Service phát sự kiện `order.created`
qua RabbitMQ. User Service nhận sự kiện và ghi log thông báo không đồng bộ. Xem log ở terminal
User Service.

Hai xe mẫu trong JSON là BMW 320i M Sport và Mercedes-Benz C 200 Avantgarde; tổng dự kiến
`3,688,000,000`.

## Chạy test

Tại thư mục gốc:

```powershell
mvn test
```

## Eureka và Docker Compose

API Gateway là điểm truy cập HTTP duy nhất cho client. Gateway định tuyến theo service ID
thông qua Eureka và Spring Cloud LoadBalancer; các service backend không publish port ra host.

- API Gateway: `http://localhost:8080`
- Eureka Dashboard: `http://localhost:8761`
- RabbitMQ Management: `http://localhost:15672`
- MySQL: `localhost:3307`

Các route client gọi qua Gateway:

- Product và category: `http://localhost:8080/api/products/**`, `/api/categories/**`
- User: `http://localhost:8080/api/users/**`
- Order: `http://localhost:8080/api/orders/**`

Gateway dùng `lb://PRODUCT-SERVICE`, `lb://USER-SERVICE` và `lb://ORDER-SERVICE`; Eureka
cung cấp danh sách instance và Spring Cloud LoadBalancer chọn instance đích. Luồng Order
Service gọi đồng bộ Product/User và luồng sự kiện RabbitMQ không thay đổi.

Chạy toàn bộ hệ thống:

```powershell
docker compose up --build -d
docker compose ps
```

Kiểm tra registry Eureka:

```powershell
Invoke-RestMethod http://localhost:8761/eureka/apps
```

Kiểm tra API qua điểm truy cập tập trung:

```powershell
Invoke-RestMethod http://localhost:8080/api/products
Invoke-RestMethod http://localhost:8080/api/users
Invoke-RestMethod http://localhost:8080/api/orders
```

Nếu host port `8080` đang được sử dụng, chạy Gateway ở port khác mà không cần dừng tiến trình
đó:

```powershell
$env:GATEWAY_HOST_PORT = "18080"
docker compose up -d api-gateway
Invoke-RestMethod http://localhost:18080/api/products
```

Chạy kiểm tra tự động giao tiếp đồng bộ:

```powershell
.\smoke-test.ps1
docker compose logs --since=30s user-service
```

## Kiểm thử bằng Postman và lỗi dịch vụ

Trong Postman tạo request thủ công tới `http://localhost:8080` (không gọi port 8081/8082/8083):

1. `GET /api/products`, `GET /api/products/1`, `GET /api/categories` — kỳ vọng 200 và
   response header `X-Gateway-Route: product-service`.
2. `GET /api/users/1` — kỳ vọng 200, header `X-Gateway-Route: user-service`.
3. `POST /api/orders`, `Content-Type: application/json`, body:

   ```json
   {
     "userId": 1,
     "items": [
       { "productId": 2, "quantity": 1 },
       { "productId": 4, "quantity": 1 }
     ]
   }
   ```

   Kỳ vọng 201, header `X-Gateway-Route: order-service`. Order Service gọi đồng bộ User/Product
   để kiểm tra và lấy thông tin snapshot, sau khi transaction commit mới phát event RabbitMQ. Xác nhận phần bất
   đồng bộ trong PowerShell:

   ```powershell
   docker compose logs --since=1m user-service
   ```

4. `GET /api/khong-ton-tai` — kỳ vọng 404 vì không có route phù hợp. `DELETE /api/categories`
   — kỳ vọng 404 do Method predicate chỉ cho phép GET.

Để thử service đích dừng và phục hồi (chạy sau khi stack đã lên):

```powershell
docker compose stop product-service
# Chờ Eureka deregister instance và Gateway cập nhật danh sách; sau đó gọi GET /api/products
# trong Postman. Kỳ vọng 503 Service Unavailable khi không còn instance.
docker compose start product-service
docker compose ps
# Đợi product-service healthy/đăng ký lại Eureka, rồi gọi lại GET /api/products; kỳ vọng 200.
```

Kết quả phụ thuộc thời gian heartbeat/registry cache nên request ngay sau khi stop có thể vẫn
đến instance vừa bị dừng. Không khởi động/tắt service trong lúc người khác đang dùng chung stack.

Luồng request: Client → Gateway match Path + Method → Eureka cung cấp service ID/instance đang
đăng ký → Spring Cloud LoadBalancer chọn instance → Gateway forward request và thêm response
header. Eureka là registry, không proxy request. LoadBalancer chọn đích; Gateway là điểm vào HTTP.
Order Service chỉ gọi User/Product trong lúc tạo đơn; xem đơn/historic orders chỉ đọc snapshot từ
`orders_db` và tiếp tục hoạt động khi Product Service dừng.

### Kiểm thử snapshot và cô lập database

1. Tạo đơn qua Gateway như trên, lưu lại `id`, `items[].unitPrice` và `total`.
2. Thay đổi giá sản phẩm qua Gateway, ví dụ:

   ```powershell
   Invoke-RestMethod -Method Patch -Uri http://localhost:8080/api/products/2/price `
     -ContentType 'application/json' -Body '{"price":1999000000}'
   ```

3. Dừng Product Service rồi truy vấn lịch sử đơn cũ qua Gateway:

   ```powershell
   docker compose stop product-service
   Invoke-RestMethod http://localhost:8080/api/orders/<id>
   Invoke-RestMethod http://localhost:8080/api/orders
   docker compose start product-service
   ```

   Response đơn cũ phải vẫn có `unitPrice` và `total` ban đầu. Chỉ luồng tạo đơn mới cần
   Product/User Service.
4. Kiểm tra tài khoản chỉ truy cập database được cấp (các lệnh truy cập chéo phải thất bại):

   ```powershell
   docker compose exec -T mysql mysql -uproduct_app -pproduct_pass -D products_db -e "SELECT COUNT(*) FROM products"
   docker compose exec -T mysql mysql -uproduct_app -pproduct_pass -D users_db -e "SELECT COUNT(*) FROM users"
   docker compose exec -T mysql mysql -uorder_app -porder_pass -D orders_db -e "SELECT COUNT(*) FROM orders"
   docker compose exec -T mysql mysql -uorder_app -porder_pass -D products_db -e "SELECT COUNT(*) FROM products"
   ```

   Các lệnh thứ hai và thứ tư phải báo `Access denied`. Không chạy lệnh dừng service khi stack
   đang được người khác dùng.

<a id="so-do-luong-request"></a>
### Sơ đồ luồng request


```mermaid
flowchart LR
    Client["Postman / Client"] -->|"HTTP :8080"| GW["API Gateway<br/>Path + Method + Filter"]
    GW -->|"lb:// service ID"| LB["Spring Cloud LoadBalancer"]
    ER["Eureka Registry"] -. "service instances" .-> LB
    LB --> PS["Product Service"]
    LB --> US["User Service"]
    LB --> OS["Order Service"]
    OS -->|"HTTP đồng bộ"| PS
    OS -->|"HTTP đồng bộ"| US
    OS -->|"order.created"| MQ["RabbitMQ"]
    MQ -->|"bất đồng bộ"| US
```

Dừng hệ thống:

```powershell
docker compose down
```
