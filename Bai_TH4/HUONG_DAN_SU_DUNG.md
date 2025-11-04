# HƯỚNG DẪN SỬ DỤNG ORDER MANAGEMENT SERVICE

## 📋 Mục lục
1. [Cài đặt và Chạy](#cài-đặt-và-chạy)
2. [Test API với Postman](#test-api-với-postman)
3. [Các Tình huống Sử dụng](#các-tình-huống-sử-dụng)
4. [Xử lý Lỗi](#xử-lý-lỗi)

## 🚀 Cài đặt và Chạy

### Bước 1: Chuẩn bị Database
```sql
-- Tạo database
CREATE DATABASE order_management_db;

-- Sử dụng database
USE order_management_db;

-- Bảng sẽ tự động được tạo khi chạy ứng dụng (JPA auto-create)
```

### Bước 2: Cấu hình
Mở file `src/main/resources/application.properties` và cập nhật:
```properties
# Thông tin database của bạn
spring.datasource.username=root
spring.datasource.password=your_password

# JWT secret (phải giống với Auth Service)
jwt.secret=your-secret-key-for-jwt-token-should-be-at-least-256-bits-long

# URL của các service khác
auth.service.url=http://localhost:8081
product.service.url=http://localhost:8080
```

### Bước 3: Chạy ứng dụng
```bash
# Sử dụng Maven
mvn spring-boot:run

# Hoặc build và chạy JAR
mvn clean package
java -jar target/order-management-1.0.0.jar
```

Ứng dụng sẽ chạy tại: **http://localhost:8082**

## 🧪 Test API với Postman

### 1. Lấy JWT Token

**Endpoint:** `POST http://localhost:8081/api/auth/login`

**Body:**
```json
{
  "username": "admin",
  "password": "password"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### 2. Tạo Đơn hàng Mới

**Endpoint:** `POST http://localhost:8082/api/orders`

**Headers:**
```
Authorization: Bearer {your-token}
Content-Type: application/json
```

**Body:**
```json
{
  "customerName": "Nguyễn Văn A",
  "customerEmail": "nguyenvana@gmail.com",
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

**Response:**
```json
{
  "success": true,
  "message": "Tạo đơn hàng thành công",
  "data": {
    "id": 1,
    "customerName": "Nguyễn Văn A",
    "customerEmail": "nguyenvana@gmail.com",
    "totalAmount": 150000.00,
    "status": "pending",
    "createdAt": "2024-11-04T21:00:00",
    "updatedAt": "2024-11-04T21:00:00",
    "orderItems": [
      {
        "id": 1,
        "orderId": 1,
        "productId": 1,
        "productName": "Laptop Dell",
        "quantity": 2,
        "unitPrice": 50000.00,
        "totalPrice": 100000.00
      }
    ]
  }
}
```

### 3. Lấy Danh sách Đơn hàng

**Endpoint:** `GET http://localhost:8082/api/orders`

**Headers:**
```
Authorization: Bearer {your-token}
```

### 4. Lấy Chi tiết Đơn hàng

**Endpoint:** `GET http://localhost:8082/api/orders/1`

**Headers:**
```
Authorization: Bearer {your-token}
```

### 5. Cập nhật Trạng thái Đơn hàng

**Endpoint:** `PUT http://localhost:8082/api/orders/1`

**Headers:**
```
Authorization: Bearer {your-token}
Content-Type: application/json
```

**Body:**
```json
{
  "status": "completed"
}
```

*Các trạng thái hợp lệ:*
- `pending` - Đang chờ xử lý
- `completed` - Đã hoàn thành
- `cancelled` - Đã hủy

### 6. Xóa Đơn hàng

**Endpoint:** `DELETE http://localhost:8082/api/orders/1`

**Headers:**
```
Authorization: Bearer {your-token}
```

### 7. Thêm Sản phẩm vào Đơn hàng

**Endpoint:** `POST http://localhost:8082/api/order-items`

**Headers:**
```
Authorization: Bearer {your-token}
Content-Type: application/json
```

**Body:**
```json
{
  "orderId": 1,
  "productId": 3,
  "quantity": 2
}
```

### 8. Cập nhật Số lượng Order Item

**Endpoint:** `PUT http://localhost:8082/api/order-items/1?quantity=5`

**Headers:**
```
Authorization: Bearer {your-token}
```

## 📝 Các Tình huống Sử dụng

### Tình huống 1: Khách hàng đặt hàng mới
1. Khách hàng chọn sản phẩm
2. Gọi API `POST /api/orders` với thông tin khách hàng và danh sách sản phẩm
3. Hệ thống kiểm tra tồn kho từ Product Service
4. Nếu đủ hàng, tạo đơn hàng với trạng thái `pending`
5. Tính tổng tiền tự động

### Tình huống 2: Cập nhật trạng thái đơn hàng
1. Admin xem danh sách đơn hàng: `GET /api/orders`
2. Chọn đơn hàng cần xử lý
3. Cập nhật trạng thái: `PUT /api/orders/{id}`
   - `pending` → `completed`: Đơn hàng đã giao thành công
   - `pending` → `cancelled`: Hủy đơn hàng

### Tình huống 3: Khách hàng thêm sản phẩm vào đơn hàng đang chờ
1. Lấy thông tin đơn hàng: `GET /api/orders/{id}`
2. Kiểm tra trạng thái là `pending`
3. Thêm sản phẩm mới: `POST /api/order-items`
4. Tổng tiền đơn hàng tự động cập nhật

### Tình huống 4: Xóa sản phẩm khỏi đơn hàng
1. Lấy danh sách order items: `GET /api/order-items`
2. Xóa item: `DELETE /api/order-items/{id}`
3. Tổng tiền đơn hàng tự động giảm

## ⚠️ Xử lý Lỗi

### Lỗi 401 - Unauthorized
```json
{
  "error": "Unauthorized",
  "message": "Token không hợp lệ hoặc không tồn tại"
}
```
**Giải pháp:** Kiểm tra lại JWT token, đăng nhập lại nếu cần.

### Lỗi 404 - Not Found
```json
{
  "timestamp": "2024-11-04T21:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Không tìm thấy đơn hàng với ID: 999"
}
```
**Giải pháp:** Kiểm tra lại ID đơn hàng.

### Lỗi 400 - Insufficient Stock
```json
{
  "timestamp": "2024-11-04T21:00:00",
  "status": 400,
  "error": "Insufficient Stock",
  "message": "Sản phẩm 'Laptop Dell' không đủ số lượng trong kho. Tồn kho: 5, Yêu cầu: 10"
}
```
**Giải pháp:** Giảm số lượng sản phẩm trong đơn hàng.

### Lỗi 400 - Validation Failed
```json
{
  "timestamp": "2024-11-04T21:00:00",
  "status": 400,
  "error": "Validation Failed",
  "errors": {
    "customerName": "Tên khách hàng không được để trống",
    "customerEmail": "Email không hợp lệ"
  }
}
```
**Giải pháp:** Kiểm tra lại dữ liệu đầu vào.

## 🔗 Tích hợp với Services khác

### Kiểm tra Product Service đang chạy
```bash
curl http://localhost:8080/api/products
```

### Kiểm tra Auth Service đang chạy
```bash
curl http://localhost:8081/api/auth/health
```

## 📊 Luồng hoạt động

```
Client → Auth Service (Login) → JWT Token
  ↓
Client → Order Service (Create Order) → Product Service (Check Stock)
  ↓
Order Service → Database (Save Order)
  ↓
Client ← Response (Order Created)
```

## 💡 Tips

1. **Luôn kiểm tra Product Service trước:** Đảm bảo Product Service đang chạy và có sản phẩm
2. **JWT Token hết hạn:** Token có thời gian sống 24h, sau đó cần đăng nhập lại
3. **Kiểm tra logs:** Xem console để debug khi có lỗi
4. **Database:** Dữ liệu được lưu tự động, không cần chạy script SQL

## 🎯 Checklist Hoàn thành

- [ ] Database đã được tạo
- [ ] Application chạy thành công trên port 8082
- [ ] Có thể lấy JWT token từ Auth Service
- [ ] Tạo đơn hàng mới thành công
- [ ] Kiểm tra tồn kho hoạt động
- [ ] Cập nhật trạng thái đơn hàng
- [ ] Thêm/xóa order items
- [ ] Tổng tiền tự động cập nhật

## 📞 Hỗ trợ

Nếu gặp vấn đề, kiểm tra:
1. Logs trong console
2. Database connection
3. Port 8082 có bị chiếm không
4. Product Service và Auth Service có đang chạy không
