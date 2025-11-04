# Order Management Service - Dịch vụ Quản lý Đơn hàng

Dịch vụ quản lý đơn hàng được xây dựng theo kiến trúc SOA (Service-Oriented Architecture) với Spring Boot.

## Thông tin dự án

- **Port**: 8082
- **Database**: MySQL (order_management_db)
- **Framework**: Spring Boot 3.1.5
- **Java Version**: 17

## Tính năng

### Quản lý Đơn hàng (Orders)
- ✅ Lấy danh sách tất cả đơn hàng
- ✅ Lấy chi tiết một đơn hàng
- ✅ Tạo đơn hàng mới (kiểm tra tồn kho từ Product Service)
- ✅ Cập nhật trạng thái đơn hàng (pending, completed, cancelled)
- ✅ Xóa đơn hàng

### Quản lý Chi tiết Đơn hàng (Order Items)
- ✅ Lấy danh sách tất cả order items
- ✅ Lấy chi tiết một order item
- ✅ Tạo order item mới
- ✅ Cập nhật order item
- ✅ Xóa order item

## Cấu trúc Database

### Bảng `orders`
```sql
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(255) NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### Bảng `order_items`
```sql
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);
```

## API Endpoints

### Orders API

#### 1. Lấy tất cả đơn hàng
```http
GET /api/orders
Authorization: Bearer {token}
```

#### 2. Lấy chi tiết đơn hàng
```http
GET /api/orders/{id}
Authorization: Bearer {token}
```

#### 3. Tạo đơn hàng mới
```http
POST /api/orders
Authorization: Bearer {token}
Content-Type: application/json

{
  "customerName": "Nguyễn Văn A",
  "customerEmail": "nguyenvana@example.com",
  "items": [
    {
      "productId": 1,
      "quantity": 2
    },
    {
      "productId": 2,
      "quantity": 1
    }
  ]
}
```

#### 4. Cập nhật trạng thái đơn hàng
```http
PUT /api/orders/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "status": "completed"
}
```
*Trạng thái hợp lệ: pending, completed, cancelled*

#### 5. Xóa đơn hàng
```http
DELETE /api/orders/{id}
Authorization: Bearer {token}
```

### Order Items API

#### 1. Lấy tất cả order items
```http
GET /api/order-items
Authorization: Bearer {token}
```

#### 2. Lấy chi tiết order item
```http
GET /api/order-items/{id}
Authorization: Bearer {token}
```

#### 3. Tạo order item mới
```http
POST /api/order-items
Authorization: Bearer {token}
Content-Type: application/json

{
  "orderId": 1,
  "productId": 3,
  "quantity": 2
}
```

#### 4. Cập nhật order item
```http
PUT /api/order-items/{id}?quantity=5
Authorization: Bearer {token}
```

#### 5. Xóa order item
```http
DELETE /api/order-items/{id}
Authorization: Bearer {token}
```

## Cấu hình

### application.properties
```properties
# Server
server.port=8082

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/order_management_db
spring.datasource.username=root
spring.datasource.password=

# JWT
jwt.secret=your-secret-key-for-jwt-token-should-be-at-least-256-bits-long

# External Services
auth.service.url=http://localhost:8081
product.service.url=http://localhost:8080
```

## Cài đặt và Chạy

### Yêu cầu
- Java 17+
- Maven 3.6+
- MySQL 8.0+

### Bước 1: Tạo Database
```sql
CREATE DATABASE order_management_db;
```

### Bước 2: Cấu hình Database
Chỉnh sửa file `application.properties` với thông tin database của bạn.

### Bước 3: Build và Run
```bash
# Build project
mvn clean install

# Run application
mvn spring-boot:run
```

Hoặc chạy trực tiếp file JAR:
```bash
java -jar target/order-management-1.0.0.jar
```

## Tích hợp với các Service khác

### 1. Auth Service (Port 8081)
- Xác thực JWT token
- Tất cả API đều yêu cầu token hợp lệ

### 2. Product Service (Port 8080)
- Kiểm tra thông tin sản phẩm
- Kiểm tra tồn kho trước khi tạo đơn hàng
- Lấy giá sản phẩm tại thời điểm đặt hàng

## Kiến trúc SOA

Dịch vụ này tuân theo các nguyên tắc SOA:
- ✅ **Độc lập**: Chạy trên port riêng (8082)
- ✅ **Database riêng**: order_management_db
- ✅ **Loose Coupling**: Giao tiếp với services khác qua REST API
- ✅ **Reusability**: API có thể được sử dụng bởi nhiều client
- ✅ **Stateless**: Mỗi request độc lập

## Xử lý lỗi

Service trả về các mã lỗi HTTP chuẩn:
- `200 OK`: Thành công
- `201 Created`: Tạo mới thành công
- `400 Bad Request`: Dữ liệu không hợp lệ
- `401 Unauthorized`: Không có quyền truy cập
- `404 Not Found`: Không tìm thấy tài nguyên
- `500 Internal Server Error`: Lỗi server

## Test API với Postman

### 1. Lấy JWT Token từ Auth Service
```http
POST http://localhost:8081/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password"
}
```

### 2. Sử dụng Token trong Order Service
Thêm header vào mọi request:
```
Authorization: Bearer {your-token-here}
```

## Tác giả
Bài thực hành SOA - Quản lý Đơn hàng

## License
MIT License
