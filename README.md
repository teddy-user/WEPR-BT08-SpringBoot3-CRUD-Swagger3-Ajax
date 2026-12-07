# Spring Boot 3 - CRUD RESTful API, Swagger 3 & AJAX (WEPR330479)

Repository thực hiện **mục 2, 3 và 4** của bài tập ngày 07/12/2026:
- **Mục 2**: CRUD RESTful API cho `Category` (upload file multipart, response chuẩn `Response(status, message, body)`).
- **Mục 3**: Cấu hình **Swagger 3 (OpenAPI 3)** với `springdoc-openapi-starter-webmvc-ui:2.2.0` (lược bỏ `springfox-swagger-ui:3.0.0` cũ dùng `javax.servlet` để tránh xung đột trên Spring Boot 3).
- **Mục 4**: CRUD RESTful API đầy đủ cho `Product` và `Category`, render giao diện quản trị bằng **jQuery AJAX** (`FormData`, Bootstrap 5 Modals) trên **Thymeleaf**.

## Yêu cầu môi trường
- **JDK 17+**
- **Maven 3.9+** (hoặc dùng Maven Wrapper `./mvnw` / `mvnw.cmd` đi kèm nếu đã sinh)

## Chạy nhanh (H2 mặc định - không cần cài DB)
Mặc định profile `h2` lưu file database tại `./data/wepr_rest_db` với `MODE=MSSQLServer` và tự seed 4 Category, 6 Product mẫu khi DB rỗng:

```bash
mvn spring-boot:run
```

Các URL sau khi chạy (cổng mặc định `8082`):
- Trang tổng quan: `http://localhost:8082/`
- Quản lý Category (AJAX): `http://localhost:8082/admin/categories/ajax`
- Quản lý Product (AJAX): `http://localhost:8082/admin/products/ajax`
- Swagger 3 UI: `http://localhost:8082/swagger-ui/index.html` (hoặc `/swagger-ui.html`)
- OpenAPI JSON: `http://localhost:8082/v3/api-docs`
- H2 Console: `http://localhost:8082/h2-console`

## Chuyển sang SQL Server hoặc MySQL
- **SQL Server** (`src/main/resources/application-sqlserver.properties`): tạo DB `wepr_rest_db`, đặt biến môi trường `DB_URL`, `DB_USER`, `DB_PASSWORD`, rồi chạy:
  ```bash
  mvn spring-boot:run -Dspring-boot.run.profiles=sqlserver
  ```
- **MySQL** (`src/main/resources/application-mysql.properties`): đặt `DB_URL`, `DB_USER`, `DB_PASSWORD`, rồi chạy:
  ```bash
  mvn spring-boot:run -Dspring-boot.run.profiles=mysql
  ```

## Danh sách API chính
### Category (`/api/category`)
- `GET /api/category?keyword=` — Danh sách / tìm kiếm Category
- `GET /api/category/{id}` & `POST /api/category/getCategory?id=` — Lấy Category theo ID
- `POST /api/category/addCategory` (`multipart/form-data`: `categoryName`, `icon` tùy chọn)
- `PUT /api/category/updateCategory` (`multipart/form-data`: `categoryId`, `categoryName`, `icon` tùy chọn)
- `DELETE /api/category/deleteCategory?categoryId=` — Xóa Category

### Product (`/api/product`)
- `GET /api/product?keyword=&categoryId=` — Danh sách / lọc Product
- `GET /api/product/{id}` & `POST /api/product/getProduct?id=` — Lấy Product theo ID
- `POST /api/product/addProduct` (`multipart/form-data`: `productName`, `unitPrice`, `discount`, `description`, `categoryId`, `quantity`, `status`, `imageFile` tùy chọn)
- `PUT /api/product/updateProduct` (`multipart/form-data`: `productId` + các trường trên)
- `DELETE /api/product/deleteProduct?productId=` — Xóa Product

### Phục vụ ảnh upload
- `GET /admin/categories/images/{filename}`
- `GET /admin/products/images/{filename}`

## Các lỗi trong PDF hướng dẫn đã được khắc phục
1. Thay `springfox-swagger-ui:3.0.0` (`javax.servlet`) bằng `springdoc-openapi-starter-webmvc-ui:2.2.0` tương thích Spring Boot 3.1.5.
2. Sửa `@DateTimeFormat(pattern = "YYYY-MM-DD hh:mi:ss")` (lỗi pattern `i`) thành `yyyy-MM-dd HH:mm:ss`.
3. Tránh `StackOverflowError` của Lombok `@Data` trên quan hệ `@OneToMany` / `@ManyToOne` và mở serialize `Product.category` (`@JsonIgnoreProperties("products")`).
4. Sửa `ProductAPIController.addProduct` copy đúng tham số request (PDF tạo `new ProductModel()` rỗng gây NPE) và bổ sung đầy đủ `getProduct`, `updateProduct`, `deleteProduct`.
5. Cho phép `icon` / `imageFile` tùy chọn (`required = false`), giữ lại ảnh cũ khi cập nhật, kiểm tra đuôi file và chặn path traversal trong `FileSystemStorageServiceImpl`.
6. Dùng chuẩn Bootstrap 5 (`data-bs-dismiss`, `bootstrap.Modal`) và jQuery `.on(...)` thay cho `.delegate(...)` + escape HTML chống XSS.
