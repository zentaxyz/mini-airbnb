package com.airbnbmini.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @Min(value = 1, message = "Số sao đánh giá từ 1 đến 5.")
        @Max(value = 5, message = "Số sao đánh giá từ 1 đến 5.")
        int rating,

        @NotBlank(message = "Vui lòng nhập nội dung nhận xét.")
        @Size(min = 5, max = 1000, message = "Nhận xét phải từ 5 đến 1000 ký tự.")
        String comment
) {}
