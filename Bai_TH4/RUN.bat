@echo off
echo ========================================
echo Order Management Service - Starting...
echo ========================================
echo.

REM Kiểm tra Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java không được tìm thấy!
    echo Vui lòng cài đặt Java 17 hoặc cao hơn.
    pause
    exit /b 1
)

echo [OK] Java đã được cài đặt
echo.

REM Kiểm tra Maven
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [WARNING] Maven không được tìm thấy trong PATH
    echo.
    echo Vui lòng chọn một trong các cách sau:
    echo 1. Cài đặt Maven: https://maven.apache.org/download.cgi
    echo 2. Sử dụng IDE (IntelliJ IDEA, Eclipse, VS Code với Extension)
    echo 3. Thêm Maven vào PATH
    echo.
    pause
    exit /b 1
)

echo [OK] Maven đã được cài đặt
echo.

echo ========================================
echo Bước 1: Build project...
echo ========================================
call mvn clean install -DskipTests
if %errorlevel% neq 0 (
    echo [ERROR] Build thất bại!
    pause
    exit /b 1
)

echo.
echo ========================================
echo Bước 2: Chạy ứng dụng...
echo ========================================
echo.
echo Ứng dụng sẽ chạy tại: http://localhost:8082
echo Nhấn Ctrl+C để dừng ứng dụng
echo.
call mvn spring-boot:run

pause
