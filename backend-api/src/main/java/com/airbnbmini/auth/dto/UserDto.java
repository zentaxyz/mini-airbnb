package com.airbnbmini.auth.dto;

import com.airbnbmini.auth.Role;
import com.airbnbmini.auth.User;

import java.time.LocalDateTime;

/**
 * Thong tin user tra ve cho client (KHONG BAO GIO tra passwordHash).
 */
public record UserDto(
        Long id,
        String fullName,
        String email,
        String phone,
        Role role,
        String avatarUrl,
        boolean active,
        LocalDateTime createdAt
) {
    public static UserDto from(User u) {
        return new UserDto(
                u.getId(),
                u.getFullName(),
                u.getEmail(),
                u.getPhone(),
                u.getRole(),
                u.getAvatarUrl(),
                u.isActive(),
                u.getCreatedAt()
        );
    }
}
