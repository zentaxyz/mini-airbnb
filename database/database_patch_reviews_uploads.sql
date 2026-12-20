/* ============================================================================
   PATCH SQL: THEM BANG DANH GIA (REVIEWS) VA DU LIEU MAU
   FILE     : database/database_patch_reviews_uploads.sql
   MUC DICH : Chay bo sung tren AirbnbMiniDB hien co MA KHONG MAT DU LIEU CU
              (khong xoa user, phong, don dat hay mat khau BCrypt da tao).
   ============================================================================ */

SET NOCOUNT ON;
GO

USE [AirbnbMiniDB];
GO

-- 1. Tao bang reviews neu chua ton tai
IF OBJECT_ID(N'dbo.reviews', N'U') IS NULL
BEGIN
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
        CONSTRAINT UQ_reviews_room_user UNIQUE (room_id, user_id) -- Moi khach danh gia toi da 1 lan / phong
    );

    CREATE INDEX IX_reviews_room_id ON dbo.reviews (room_id, created_at DESC);
    PRINT N'Đã tạo bảng dbo.reviews.';
END
ELSE
BEGIN
    PRINT N'Bảng dbo.reviews đã tồn tại, bỏ qua bước tạo.';
END
GO

-- 2. Them vai bai review mau (chi chen neu chua co review cua cap room/user do)
DECLARE @guest1 BIGINT = (SELECT id FROM dbo.users WHERE email = N'guest1@airbnbmini.local');
DECLARE @guest2 BIGINT = (SELECT id FROM dbo.users WHERE email = N'guest2@airbnbmini.local');
DECLARE @room1  BIGINT = (SELECT id FROM dbo.rooms WHERE title = N'Studio ấm cúng gần Hồ Hoàn Kiếm');
DECLARE @room2  BIGINT = (SELECT id FROM dbo.rooms WHERE title = N'Homestay ban công xanh view Hồ Tây');
DECLARE @room4  BIGINT = (SELECT id FROM dbo.rooms WHERE title = N'Căn hộ mặt biển Mỹ Khê đón bình minh');
DECLARE @room6  BIGINT = (SELECT id FROM dbo.rooms WHERE title = N'Loft hiện đại trung tâm Quận 1');

IF @room1 IS NOT NULL AND @guest2 IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM dbo.reviews WHERE room_id = @room1 AND user_id = @guest2)
    INSERT INTO dbo.reviews (room_id, user_id, rating, comment)
    VALUES (@room1, @guest2, 5, N'Phòng rất sạch sẽ, sáng sủa, đi bộ ra Hồ Gươm chỉ 5 phút. Chủ nhà hỗ trợ nhiệt tình!');

IF @room6 IS NOT NULL AND @guest1 IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM dbo.reviews WHERE room_id = @room6 AND user_id = @guest1)
    INSERT INTO dbo.reviews (room_id, user_id, rating, comment)
    VALUES (@room6, @guest1, 4, N'Thiết kế gác lửng đẹp, tự check-in tiện lợi. Buổi tối hơi ồn nhẹ vì ở ngay trung tâm Quận 1.');

IF @room4 IS NOT NULL AND @guest2 IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM dbo.reviews WHERE room_id = @room4 AND user_id = @guest2)
    INSERT INTO dbo.reviews (room_id, user_id, rating, comment)
    VALUES (@room4, @guest2, 5, N'View biển Mỹ Khê buổi sáng cực đỉnh! Bếp đầy đủ dụng cụ, chắc chắn sẽ quay lại.');

IF @room2 IS NOT NULL AND @guest1 IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM dbo.reviews WHERE room_id = @room2 AND user_id = @guest1)
    INSERT INTO dbo.reviews (room_id, user_id, rating, comment)
    VALUES (@room2, @guest1, 5, N'Ban công nhiều cây xanh rất chill, không gian yên tĩnh, phù hợp nghỉ cuối tuần.');
GO

-- 3. Kiem tra ket qua
SELECT COUNT(*) AS tong_so_review FROM dbo.reviews;
GO
