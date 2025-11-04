# HƯỚNG DẪN CÀI ĐẶT VÀ CHẠY

## Yêu cầu hệ thống

### 1. Java Development Kit (JDK) 17+
- **Tải về**: https://www.oracle.com/java/technologies/downloads/#java17
- **Kiểm tra**: Mở Command Prompt và chạy:
  ```bash
  java -version
  ```
  Kết quả phải hiển thị Java 17 hoặc cao hơn.

### 2. Apache Maven 3.6+
- **Tải về**: https://maven.apache.org/download.cgi
- **Cài đặt**:
  1. Giải nén file tải về (ví dụ: `C:\Program Files\Apache\maven`)
  2. Thêm Maven vào PATH:
     - Mở System Properties → Environment Variables
     - Thêm vào PATH: `C:\Program Files\Apache\maven\bin`
- **Kiểm tra**:
  ```bash
  mvn -version
  ```

### 3. MySQL 8.0+
- **Tải về**: https://dev.mysql.com/downloads/mysql/
- **Cài đặt**: Sử dụng MySQL Installer
- **Khởi động**: MySQL phải đang chạy (port 3306)

## Cách chạy ứng dụng

### Cách 1: Sử dụng file RUN.bat (Đơn giản nhất)
```bash
# Chỉ cần double-click file RUN.bat
RUN.bat
```

### Cách 2: Sử dụng Maven Command Line
```bash
# Build project
mvn clean install -DskipTests

# Chạy ứng dụng
mvn spring-boot:run
```

### Cách 3: Sử dụng IntelliJ IDEA
1. Mở IntelliJ IDEA
2. File → Open → Chọn thư mục `Bai_TH4`
3. Đợi Maven import dependencies
4. Chuột phải vào `OrderManagementApplication.java`
5. Chọn "Run 'OrderManagementApplication'"

### Cách 4: Sử dụng Visual Studio Code
1. Cài Extension: "Extension Pack for Java"
2. Mở thư mục `Bai_TH4`
3. Mở file `OrderManagementApplication.java`
4. Nhấn F5 hoặc click "Run" phía trên hàm main()

### Cách 5: Sử dụng Eclipse
1. File → Import → Existing Maven Projects
2. Chọn thư mục `Bai_TH4`
3. Chuột phải vào project → Run As → Spring Boot App

## Cấu hình trước khi chạy

### 1. Cấu hình Database
Mở file `src/main/resources/application.properties`:

```properties
# Thay đổi username và password MySQL của bạn
spring.datasource.username=root
spring.datasource.password=your_password_here
```

### 2. Tạo Database (Tùy chọn)
Database sẽ tự động được tạo, nhưng bạn có thể tạo thủ công:

```sql
CREATE DATABASE order_management_db;
```

### 3. Kiểm tra các Service khác
Đảm bảo các service sau đang chạy:
- **Product Service**: http://localhost:8080
- **Auth Service**: http://localhost:8081

## Kiểm tra ứng dụng đã chạy

Sau khi chạy thành công, bạn sẽ thấy:
```
Started OrderManagementApplication in X.XXX seconds
```

Truy cập: **http://localhost:8082**

## Xử lý lỗi thường gặp

### Lỗi: "Port 8082 is already in use"
**Giải pháp**:
1. Tìm process đang dùng port 8082:
   ```bash
   netstat -ano | findstr :8082
   ```
2. Kill process:
   ```bash
   taskkill /PID <process_id> /F
   ```
3. Hoặc đổi port trong `application.properties`:
   ```properties
   server.port=8083
   ```

### Lỗi: "Access denied for user 'root'@'localhost'"
**Giải pháp**: Kiểm tra lại username/password MySQL trong `application.properties`

### Lỗi: "Communications link failure"
**Giải pháp**: 
1. Kiểm tra MySQL đang chạy
2. Kiểm tra port MySQL (mặc định 3306)
3. Kiểm tra firewall

### Lỗi: "Could not resolve dependencies"
**Giải pháp**:
```bash
mvn clean install -U
```

### Lỗi: "JAVA_HOME not set"
**Giải pháp**: Thêm JAVA_HOME vào Environment Variables:
- Variable: `JAVA_HOME`
- Value: `C:\Program Files\Java\jdk-17` (đường dẫn cài Java của bạn)

## Test API

### 1. Lấy JWT Token từ Auth Service
```bash
curl -X POST http://localhost:8081/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"admin\",\"password\":\"password\"}"
```

### 2. Test Order Service
```bash
curl -X GET http://localhost:8082/api/orders ^
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## Tài liệu bổ sung

- **README.md**: Tài liệu tổng quan về dự án
- **HUONG_DAN_SU_DUNG.md**: Hướng dẫn sử dụng API chi tiết
- **API Documentation**: Xem trong README.md

## Hỗ trợ

Nếu gặp vấn đề:
1. Kiểm tra logs trong console
2. Kiểm tra file `application.properties`
3. Đảm bảo MySQL đang chạy
4. Đảm bảo port 8082 không bị chiếm

## Checklist trước khi chạy

- [ ] Java 17+ đã cài đặt
- [ ] Maven đã cài đặt và có trong PATH
- [ ] MySQL đang chạy
- [ ] Đã cấu hình username/password trong application.properties
- [ ] Product Service (port 8080) đang chạy
- [ ] Auth Service (port 8081) đang chạy
- [ ] Port 8082 không bị chiếm

---

**Chúc bạn thành công! 🚀**
