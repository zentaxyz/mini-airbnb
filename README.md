# Airbnb Mini — Đồ án Java Fullstack (Nhóm 5 sinh viên)

Ứng dụng đặt phòng kiểu Airbnb xây dựng theo mô hình **3 tầng Client–Server**, cho phép **ứng dụng PC (Java Swing)** và **ứng dụng Android (Java)** dùng chung một nguồn dữ liệu thông qua **REST API (Spring Boot)**.

## Kiến trúc 4 thư mục

| Thư mục | Công nghệ | Vai trò |
| :--- | :--- | :--- |
| `backend-api/` | Spring Boot 3.4.x (Maven, JDK 17+), JPA, SQL Server | REST API trả JSON, bảo mật BCrypt + JWT, xử lý nghiệp vụ & kiểm tra trùng lịch |
| `pc-swing-client/` | Java Swing + FlatLaf 3.5.x (Maven, NetBeans `.form`) | Ứng dụng máy tính (Guest / Host / Admin), giao diện hiện đại dễ kéo thả |
| `android-java-client/` | Android Java thuần + XML + Retrofit 2 | Ứng dụng điện thoại (Guest: đăng nhập, xem phòng, chi tiết, đặt phòng) |
| `database/` | SQL Server (`database_init.sql`) | Tạo bảng, khóa ngoại, index và dữ liệu mẫu tiếng Việt |

## Quy tắc bảo mật nhóm

- **Không** đẩy `application.properties` (chứa mật khẩu SQL Server / JWT secret) lên Git. File này đã được chặn trong `.gitignore`.
- Chỉ đẩy `application-example.properties` (bản mẫu không chứa mật khẩu thật).
- Client PC và Android **không** kết nối trực tiếp vào SQL Server; mọi thao tác đều đi qua `/backend-api`.

## Tài khoản mẫu (kích hoạt mật khẩu ở Phase 1)

| Vai trò | Email |
| :--- | :--- |
| `ADMIN` | `admin@airbnbmini.local` |
| `HOST` | `host.hn@airbnbmini.local`, `host.hcm@airbnbmini.local` |
| `GUEST` | `guest1@airbnbmini.local`, `guest2@airbnbmini.local` |

*(Chuỗi băm BCrypt thật sẽ được `DataInitializer` tự khởi tạo ở Phase 1 khi chạy backend ở môi trường dev.)*
