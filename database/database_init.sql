/* ============================================================================
   DỰ ÁN: AIRBNB MINI (FULLSTACK: SPRING BOOT + JAVA SWING + ANDROID JAVA)
   FILE : database/database_init.sql
   MÔ TẢ: Tạo database AirbnbMiniDB, bảng, khóa ngoại, ràng buộc, index
          và dữ liệu mẫu tiếng Việt để demo ngay trên SQL Server.
   LƯU Ý: Chạy lại file này sẽ XÓA và tạo lại toàn bộ bảng + dữ liệu mẫu!
   ============================================================================ */

SET NOCOUNT ON;
GO

-- 1. Tạo Database nếu chưa tồn tại (hỗ trợ tiếng Việt với collation CI_AS)
IF DB_ID(N'AirbnbMiniDB') IS NULL
BEGIN
    CREATE DATABASE [AirbnbMiniDB]
    COLLATE Vietnamese_CI_AS;
    PRINT N'Đã tạo database AirbnbMiniDB.';
END
ELSE
BEGIN
    PRINT N'Database AirbnbMiniDB đã tồn tại, tiến hành làm mới bảng.';
END
GO

USE [AirbnbMiniDB];
GO

-- 2. Xóa bảng cũ theo đúng thứ tự khóa ngoại (bảng con trước, bảng cha sau)
IF OBJECT_ID(N'dbo.reviews', N'U')     IS NOT NULL DROP TABLE dbo.reviews;
IF OBJECT_ID(N'dbo.bookings', N'U')    IS NOT NULL DROP TABLE dbo.bookings;
IF OBJECT_ID(N'dbo.room_images', N'U') IS NOT NULL DROP TABLE dbo.room_images;
IF OBJECT_ID(N'dbo.rooms', N'U')       IS NOT NULL DROP TABLE dbo.rooms;
IF OBJECT_ID(N'dbo.users', N'U')       IS NOT NULL DROP TABLE dbo.users;
GO

-- ============================================================================
-- 3. TẠO CẤU TRÚC BẢNG (CHUẨN HÓA, ĐƠN GIẢN, DỄ BẢO VỆ)
-- ============================================================================

-- 3.1. Bảng người dùng (phân quyền RBAC 3 vai trò: GUEST, HOST, ADMIN)
CREATE TABLE dbo.users (
    id            BIGINT IDENTITY(1,1) NOT NULL,
    full_name     NVARCHAR(100)        NOT NULL,
    email         NVARCHAR(120)        NOT NULL,
    phone         NVARCHAR(20)         NULL,
    password_hash NVARCHAR(255)        NOT NULL, -- Lưu chuỗi băm BCrypt ($2a$10$...)
    role          NVARCHAR(20)         NOT NULL CONSTRAINT DF_users_role DEFAULT N'GUEST',
    avatar_url    NVARCHAR(500)        NULL,
    is_active     BIT                  NOT NULL CONSTRAINT DF_users_is_active DEFAULT 1, -- 0 = Admin đã khóa
    created_at    DATETIME2            NOT NULL CONSTRAINT DF_users_created_at DEFAULT SYSDATETIME(),
    updated_at    DATETIME2            NOT NULL CONSTRAINT DF_users_updated_at DEFAULT SYSDATETIME(),

    CONSTRAINT PK_users PRIMARY KEY CLUSTERED (id),
    CONSTRAINT UQ_users_email UNIQUE (email),
    CONSTRAINT CK_users_role CHECK (role IN (N'GUEST', N'HOST', N'ADMIN'))
);
GO

-- 3.2. Bảng phòng cho thuê
CREATE TABLE dbo.rooms (
    id              BIGINT IDENTITY(1,1) NOT NULL,
    host_id         BIGINT               NOT NULL,
    title           NVARCHAR(150)        NOT NULL,
    description     NVARCHAR(MAX)        NULL,
    room_type       NVARCHAR(30)         NOT NULL CONSTRAINT DF_rooms_type DEFAULT N'APARTMENT',
    city            NVARCHAR(80)         NOT NULL,
    district        NVARCHAR(80)         NULL,
    address         NVARCHAR(255)        NOT NULL,
    price_per_night DECIMAL(12,0)        NOT NULL, -- Đơn vị: VNĐ (không dùng số thập phân)
    max_guests      INT                  NOT NULL CONSTRAINT DF_rooms_max_guests DEFAULT 2,
    bedrooms        INT                  NOT NULL CONSTRAINT DF_rooms_bedrooms DEFAULT 1,
    bathrooms       INT                  NOT NULL CONSTRAINT DF_rooms_bathrooms DEFAULT 1,
    amenities       NVARCHAR(500)        NULL,     -- Danh sách tiện ích cách nhau bởi dấu phẩy
    thumbnail_url   NVARCHAR(500)        NULL,     -- Ảnh đại diện cho thẻ Card UI
    status          NVARCHAR(20)         NOT NULL CONSTRAINT DF_rooms_status DEFAULT N'PENDING',
    created_at      DATETIME2            NOT NULL CONSTRAINT DF_rooms_created_at DEFAULT SYSDATETIME(),
    updated_at      DATETIME2            NOT NULL CONSTRAINT DF_rooms_updated_at DEFAULT SYSDATETIME(),

    CONSTRAINT PK_rooms PRIMARY KEY CLUSTERED (id),
    CONSTRAINT FK_rooms_host FOREIGN KEY (host_id) REFERENCES dbo.users(id) ON DELETE NO ACTION,
    CONSTRAINT CK_rooms_price CHECK (price_per_night > 0),
    CONSTRAINT CK_rooms_max_guests CHECK (max_guests >= 1),
    CONSTRAINT CK_rooms_bedrooms CHECK (bedrooms >= 0),
    CONSTRAINT CK_rooms_bathrooms CHECK (bathrooms >= 1),
    CONSTRAINT CK_rooms_type CHECK (room_type IN (N'PRIVATE_ROOM', N'APARTMENT', N'HOMESTAY', N'VILLA')),
    CONSTRAINT CK_rooms_status CHECK (status IN (N'PENDING', N'APPROVED', N'REJECTED', N'HIDDEN'))
);
GO

-- 3.3. Bảng ảnh chi tiết của phòng (hiển thị gallery ở màn hình chi tiết)
CREATE TABLE dbo.room_images (
    id         BIGINT IDENTITY(1,1) NOT NULL,
    room_id    BIGINT               NOT NULL,
    image_url  NVARCHAR(500)        NOT NULL,
    sort_order INT                  NOT NULL CONSTRAINT DF_room_images_sort DEFAULT 1,

    CONSTRAINT PK_room_images PRIMARY KEY CLUSTERED (id),
    CONSTRAINT FK_room_images_room FOREIGN KEY (room_id) REFERENCES dbo.rooms(id) ON DELETE CASCADE
);
GO

-- 3.4. Bảng đơn đặt phòng
CREATE TABLE dbo.bookings (
    id           BIGINT IDENTITY(1,1) NOT NULL,
    room_id      BIGINT               NOT NULL,
    guest_id     BIGINT               NOT NULL,
    check_in     DATE                 NOT NULL,
    check_out    DATE                 NOT NULL,
    nights       INT                  NOT NULL,
    num_guests   INT                  NOT NULL,
    total_price  DECIMAL(14,0)        NOT NULL, -- = nights * price_per_night (Backend tự tính lại để tránh gian lận)
    status       NVARCHAR(20)         NOT NULL CONSTRAINT DF_bookings_status DEFAULT N'PENDING',
    note         NVARCHAR(500)        NULL,
    created_at   DATETIME2            NOT NULL CONSTRAINT DF_bookings_created_at DEFAULT SYSDATETIME(),
    updated_at   DATETIME2            NOT NULL CONSTRAINT DF_bookings_updated_at DEFAULT SYSDATETIME(),

    CONSTRAINT PK_bookings PRIMARY KEY CLUSTERED (id),
    CONSTRAINT FK_bookings_room FOREIGN KEY (room_id) REFERENCES dbo.rooms(id) ON DELETE NO ACTION,
    CONSTRAINT FK_bookings_guest FOREIGN KEY (guest_id) REFERENCES dbo.users(id) ON DELETE NO ACTION,
    CONSTRAINT CK_bookings_dates CHECK (check_out > check_in),
    CONSTRAINT CK_bookings_nights CHECK (nights >= 1),
    CONSTRAINT CK_bookings_num_guests CHECK (num_guests >= 1),
    CONSTRAINT CK_bookings_total_price CHECK (total_price > 0),
    CONSTRAINT CK_bookings_status CHECK (status IN (N'PENDING', N'CONFIRMED', N'REJECTED', N'CANCELLED', N'COMPLETED'))
);
GO

-- ============================================================================
-- 4. TẠO INDEX ĐỂ TĂNG TỐC TÌM KIẾM, LỌC & KIỂM TRA TRÙNG LỊCH
-- ============================================================================
CREATE INDEX IX_rooms_status_city_price ON dbo.rooms (status, city, price_per_night);
CREATE INDEX IX_rooms_host_id           ON dbo.rooms (host_id);
CREATE INDEX IX_bookings_room_dates     ON dbo.bookings (room_id, status, check_in, check_out);
CREATE INDEX IX_bookings_guest_id       ON dbo.bookings (guest_id);
GO

-- 3.5. Bảng đánh giá & bài review (1–5 sao, mỗi khách đánh giá tối đa 1 lần / phòng)
CREATE TABLE dbo.reviews (
    id         BIGINT IDENTITY(1,1) NOT NULL,
    room_id    BIGINT               NOT NULL,
    user_id    BIGINT               NOT NULL,
    rating     INT                  NOT NULL,
    comment    NVARCHAR(1000)       NULL,
    created_at DATETIME2            NOT NULL CONSTRAINT DF_reviews_created_at DEFAULT SYSDATETIME(),
    updated_at DATETIME2            NOT NULL CONSTRAINT DF_reviews_updated_at DEFAULT SYSDATETIME(),

    CONSTRAINT PK_reviews PRIMARY KEY CLUSTERED (id),
    CONSTRAINT FK_reviews_room FOREIGN KEY (room_id) REFERENCES dbo.rooms(id) ON DELETE NO ACTION,
    CONSTRAINT FK_reviews_user FOREIGN KEY (user_id) REFERENCES dbo.users(id) ON DELETE NO ACTION,
    CONSTRAINT CK_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT UQ_reviews_room_user UNIQUE (room_id, user_id)
);
GO
CREATE INDEX IX_reviews_room_id ON dbo.reviews (room_id, created_at DESC);
GO

-- ============================================================================
-- 5. DỮ LIỆU MẪU (DEMO)
--    LƯU Ý BẢO MẬT: Cột password_hash ở đây là chuỗi đánh dấu chưa kích hoạt
--    (không lưu mật khẩu thô trong file SQL). Khi chạy Backend ở Phase 1 lần đầu,
--    DataInitializer sẽ tự động băm bằng BCryptPasswordEncoder thành hash chuẩn
--    ($2a$10$...) cho mật khẩu demo mặc định (chỉ bật ở môi trường dev).
-- ============================================================================

-- 5.1. Tài khoản mẫu (1 Admin, 2 Host, 2 Guest)
INSERT INTO dbo.users (full_name, email, phone, password_hash, role, avatar_url, is_active)
VALUES
    (N'Nguyễn Quản Trị', N'admin@airbnbmini.local',    N'0901000001', N'PENDING_BCRYPT_INIT', N'ADMIN', N'https://picsum.photos/seed/avatar-admin/200/200', 1),
    (N'Trần Minh Tuấn',  N'host.hn@airbnbmini.local',  N'0902000002', N'PENDING_BCRYPT_INIT', N'HOST',  N'https://picsum.photos/seed/avatar-host1/200/200', 1),
    (N'Lê Thu Hà',       N'host.hcm@airbnbmini.local', N'0903000003', N'PENDING_BCRYPT_INIT', N'HOST',  N'https://picsum.photos/seed/avatar-host2/200/200', 1),
    (N'Phạm Anh Khoa',   N'guest1@airbnbmini.local',   N'0904000004', N'PENDING_BCRYPT_INIT', N'GUEST', N'https://picsum.photos/seed/avatar-guest1/200/200', 1),
    (N'Hoàng Lan Anh',   N'guest2@airbnbmini.local',   N'0905000005', N'PENDING_BCRYPT_INIT', N'GUEST', N'https://picsum.photos/seed/avatar-guest2/200/200', 1);
GO

-- 5.2. Phòng mẫu (8 phòng: Hà Nội, Đà Nẵng, TP. Hồ Chí Minh)
--      Gồm đủ trạng thái APPROVED, PENDING (chờ Admin duyệt) và HIDDEN (Host ẩn)
DECLARE @hostHnId  BIGINT = (SELECT id FROM dbo.users WHERE email = N'host.hn@airbnbmini.local');
DECLARE @hostHcmId BIGINT = (SELECT id FROM dbo.users WHERE email = N'host.hcm@airbnbmini.local');

INSERT INTO dbo.rooms (
    host_id, title, description, room_type, city, district, address,
    price_per_night, max_guests, bedrooms, bathrooms, amenities, thumbnail_url, status
)
VALUES
    -- Hà Nội
    (@hostHnId,
     N'Studio ấm cúng gần Hồ Hoàn Kiếm',
     N'Căn studio sáng sủa, đầy đủ bếp nhỏ và bàn làm việc, chỉ mất 5 phút đi bộ ra Hồ Gươm và phố đi bộ.',
     N'APARTMENT', N'Hà Nội', N'Hoàn Kiếm', N'24 Hàng Trống, Hoàn Kiếm, Hà Nội',
     650000, 2, 1, 1, N'Wifi,Điều hòa,Bếp nhỏ,Smart TV,Bàn làm việc',
     N'https://picsum.photos/seed/hn-studio-1/800/600', N'APPROVED'),

    (@hostHnId,
     N'Homestay ban công xanh view Hồ Tây',
     N'Không gian yên tĩnh, ban công nhiều cây xanh thoáng mát, phù hợp cho cặp đôi hoặc nhóm bạn nghỉ cuối tuần.',
     N'HOMESTAY', N'Hà Nội', N'Tây Hồ', N'118 Trích Sài, Tây Hồ, Hà Nội',
     920000, 4, 2, 1, N'Wifi,Điều hòa,Ban công,Máy giặt,Bếp,Chỗ để xe máy',
     N'https://picsum.photos/seed/hn-westlake-2/800/600', N'APPROVED'),

    (@hostHnId,
     N'Phòng riêng tối giản phố cổ Tạ Hiện',
     N'Phòng riêng sạch sẽ, cách âm tốt ngay trung tâm phố cổ, thuận tiện thưởng thức ẩm thực Hà Nội.',
     N'PRIVATE_ROOM', N'Hà Nội', N'Hoàn Kiếm', N'15 Lương Ngọc Quyến, Hoàn Kiếm, Hà Nội',
     450000, 2, 1, 1, N'Wifi,Điều hòa,Nước nóng,Máy sấy tóc',
     N'https://picsum.photos/seed/hn-oldquarter-3/800/600', N'APPROVED'),

    -- Đà Nẵng
    (@hostHnId,
     N'Căn hộ mặt biển Mỹ Khê đón bình minh',
     N'Căn hộ tầng cao nhìn thẳng ra bãi biển Mỹ Khê, cửa kính lớn tràn ngập ánh nắng tự nhiên.',
     N'APARTMENT', N'Đà Nẵng', N'Sơn Trà', N'208 Võ Nguyên Giáp, Sơn Trà, Đà Nẵng',
     1150000, 4, 2, 2, N'Wifi,Điều hòa,View biển,Bếp,Máy giặt,Hồ bơi chung',
     N'https://picsum.photos/seed/dn-mykhe-4/800/600', N'APPROVED'),

    (@hostHnId,
     N'Biệt thự mini có hồ bơi gần Cầu Rồng',
     N'Biệt thự riêng tư có hồ bơi mini và sân BBQ, rất thích hợp cho gia đình hoặc nhóm sinh viên đi du lịch.',
     N'VILLA', N'Đà Nẵng', N'Hải Châu', N'62 Bạch Đằng, Hải Châu, Đà Nẵng',
     2800000, 8, 4, 3, N'Wifi,Điều hòa,Hồ bơi riêng,Sân BBQ,Bếp lớn,Chỗ đậu ô tô',
     N'https://picsum.photos/seed/dn-villa-5/800/600', N'APPROVED'),

    -- TP. Hồ Chí Minh
    (@hostHcmId,
     N'Loft hiện đại trung tâm Quận 1',
     N'Thiết kế gác lửng trẻ trung, tự check-in bằng khóa mã số, gần chợ Bến Thành và phố đi bộ Nguyễn Huệ.',
     N'APARTMENT', N'TP. Hồ Chí Minh', N'Quận 1', N'88 Lê Thánh Tôn, Quận 1, TP. Hồ Chí Minh',
     1050000, 3, 1, 1, N'Wifi,Điều hòa,Tự check-in,Bếp,Smart TV,Máy giặt',
     N'https://picsum.photos/seed/hcm-loft-6/800/600', N'APPROVED'),

    (@hostHcmId,
     N'Phòng studio yên tĩnh Thảo Điền',
     N'Khu dân cư nhiều quán cà phê đẹp, phù hợp làm việc từ xa (workcation). Bài đăng mẫu chờ Admin duyệt.',
     N'PRIVATE_ROOM', N'TP. Hồ Chí Minh', N'TP. Thủ Đức', N'45 Xuân Thủy, Thảo Điền, TP. Thủ Đức, TP. Hồ Chí Minh',
     780000, 2, 1, 1, N'Wifi,Điều hòa,Bàn làm việc,Thang máy,Bảo vệ 24/7',
     N'https://picsum.photos/seed/hcm-thaodien-7/800/600', N'PENDING'),

    (@hostHcmId,
     N'Homestay gác mái ấm áp gần Landmark 81',
     N'Không gian gỗ ấm cúng, cách Landmark 81 khoảng 7 phút chạy xe. Phòng mẫu đang được Host tạm ẩn.',
     N'HOMESTAY', N'TP. Hồ Chí Minh', N'Bình Thạnh', N'192 Nguyễn Hữu Cảnh, Bình Thạnh, TP. Hồ Chí Minh',
     850000, 2, 1, 1, N'Wifi,Điều hòa,Bếp nhỏ,Ban công',
     N'https://picsum.photos/seed/hcm-lm81-8/800/600', N'HIDDEN');
GO

-- 5.3. Ảnh chi tiết mẫu (gallery) cho vài phòng tiêu biểu
DECLARE @r1 BIGINT = (SELECT id FROM dbo.rooms WHERE title = N'Studio ấm cúng gần Hồ Hoàn Kiếm');
DECLARE @r4 BIGINT = (SELECT id FROM dbo.rooms WHERE title = N'Căn hộ mặt biển Mỹ Khê đón bình minh');
DECLARE @r6 BIGINT = (SELECT id FROM dbo.rooms WHERE title = N'Loft hiện đại trung tâm Quận 1');

INSERT INTO dbo.room_images (room_id, image_url, sort_order)
VALUES
    (@r1, N'https://picsum.photos/seed/hn-studio-1/800/600', 1),
    (@r1, N'https://picsum.photos/seed/hn-studio-1b/800/600', 2),
    (@r1, N'https://picsum.photos/seed/hn-studio-1c/800/600', 3),
    (@r4, N'https://picsum.photos/seed/dn-mykhe-4/800/600', 1),
    (@r4, N'https://picsum.photos/seed/dn-mykhe-4b/800/600', 2),
    (@r6, N'https://picsum.photos/seed/hcm-loft-6/800/600', 1),
    (@r6, N'https://picsum.photos/seed/hcm-loft-6b/800/600', 2);
GO

-- 5.4. Đơn đặt phòng mẫu (dùng ngày tương đối theo hôm nay để luôn demo được)
DECLARE @today   DATE   = CAST(GETDATE() AS DATE);
DECLARE @guest1  BIGINT = (SELECT id FROM dbo.users WHERE email = N'guest1@airbnbmini.local');
DECLARE @guest2  BIGINT = (SELECT id FROM dbo.users WHERE email = N'guest2@airbnbmini.local');
DECLARE @room1   BIGINT = (SELECT id FROM dbo.rooms WHERE title = N'Studio ấm cúng gần Hồ Hoàn Kiếm');
DECLARE @room2   BIGINT = (SELECT id FROM dbo.rooms WHERE title = N'Homestay ban công xanh view Hồ Tây');
DECLARE @room4   BIGINT = (SELECT id FROM dbo.rooms WHERE title = N'Căn hộ mặt biển Mỹ Khê đón bình minh');
DECLARE @room6   BIGINT = (SELECT id FROM dbo.rooms WHERE title = N'Loft hiện đại trung tâm Quận 1');

INSERT INTO dbo.bookings (room_id, guest_id, check_in, check_out, nights, num_guests, total_price, status, note)
VALUES
    -- Đơn đã hoàn thành trong quá khứ (xem lịch sử)
    (@room1, @guest1, DATEADD(DAY, -10, @today), DATEADD(DAY, -8, @today), 2, 2, 1300000, N'COMPLETED', N'Phòng sạch, check-in thuận tiện.'),
    -- Đơn đã xác nhận sắp tới (dùng để test CHẶN TRÙNG LỊCH ở phòng 1)
    (@room1, @guest2, DATEADD(DAY, 3, @today),   DATEADD(DAY, 5, @today),  2, 2, 1300000, N'CONFIRMED', N'Xin nhận phòng lúc 14h.'),
    -- Đơn chờ chủ nhà duyệt (dùng để test Host duyệt/từ chối hoặc Guest hủy)
    (@room4, @guest1, DATEADD(DAY, 7, @today),   DATEADD(DAY, 10, @today), 3, 3, 3450000, N'PENDING',   N'Đi cùng gia đình, cần thêm khăn tắm.'),
    -- Đơn đã hủy (KHÔNG được chặn lịch người khác đặt lại khoảng ngày này)
    (@room2, @guest2, DATEADD(DAY, 12, @today),  DATEADD(DAY, 14, @today), 2, 2, 1840000, N'CANCELLED', N'Thay đổi lịch công tác.'),
    -- Đơn đã xác nhận ở TP.HCM
    (@room6, @guest1, DATEADD(DAY, 4, @today),   DATEADD(DAY, 6, @today),  2, 2, 2100000, N'CONFIRMED', N'Gửi giúp mình mã khóa trước giờ đến.');
GO

-- ============================================================================
-- 6. KIỂM TRA NHANH KẾT QUẢ SAU KHI CHẠY
-- ============================================================================
SELECT N'users'       AS bang, COUNT(*) AS so_dong FROM dbo.users
UNION ALL
SELECT N'rooms'       AS bang, COUNT(*) AS so_dong FROM dbo.rooms
UNION ALL
SELECT N'room_images' AS bang, COUNT(*) AS so_dong FROM dbo.room_images
UNION ALL
SELECT N'bookings'    AS bang, COUNT(*) AS so_dong FROM dbo.bookings;
GO

PRINT N'Hoàn tất khởi tạo dữ liệu mẫu AirbnbMiniDB!';
GO
