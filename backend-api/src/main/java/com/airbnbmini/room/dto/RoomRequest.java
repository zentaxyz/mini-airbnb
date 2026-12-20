package com.airbnbmini.room.dto;

import com.airbnbmini.room.RoomType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record RoomRequest(
        @NotBlank(message = "Tiêu đề phòng không được để trống.")
        @Size(min = 5, max = 150, message = "Tiêu đề phải từ 5 đến 150 ký tự.")
        String title,

        String description,

        @NotNull(message = "Loại phòng không được để trống.")
        RoomType roomType,

        @NotBlank(message = "Thành phố không được để trống.")
        @Size(max = 80)
        String city,

        @Size(max = 80)
        String district,

        @NotBlank(message = "Địa chỉ không được để trống.")
        @Size(max = 255)
        String address,

        @NotNull(message = "Giá mỗi đêm không được để trống.")
        @DecimalMin(value = "50000", message = "Giá mỗi đêm tối thiểu 50.000 VNĐ.")
        BigDecimal pricePerNight,

        @Min(value = 1, message = "Số khách tối đa ít nhất là 1.")
        int maxGuests,

        @Min(value = 0, message = "Số phòng ngủ không được âm.")
        int bedrooms,

        @Min(value = 1, message = "Số phòng tắm ít nhất là 1.")
        int bathrooms,

        @Size(max = 500)
        String amenities,

        @Size(max = 500)
        String thumbnailUrl,

        List<String> galleryUrls
) {}
