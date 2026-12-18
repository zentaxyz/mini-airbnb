package com.airbnbmini.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Họ tên không được để trống.")
        @Size(min = 2, max = 100, message = "Họ tên phải từ 2 đến 100 ký tự.")
        String fullName,

        @NotBlank(message = "Email không được để trống.")
        @Email(message = "Email không đúng định dạng.")
        String email,

        @NotBlank(message = "Số điện thoại không được để trống.")
        @Pattern(regexp = "^(0|\\+84)[0-9]{9,10}$", message = "Số điện thoại Việt Nam không hợp lệ.")
        String phone,

        @NotBlank(message = "Mật khẩu không được để trống.")
        @Size(min = 6, max = 72, message = "Mật khẩu phải từ 6 đến 72 ký tự.")
        String password,

        // Chi cho phep dang ky GUEST hoac HOST (mac dinh GUEST). Khong cho tu dang ky ADMIN!
        String role
) {}
