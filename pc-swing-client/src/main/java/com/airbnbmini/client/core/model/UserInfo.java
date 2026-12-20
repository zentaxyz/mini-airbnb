package com.airbnbmini.client.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserInfo(
        Long id,
        String fullName,
        String email,
        String phone,
        String role,
        String avatarUrl,
        boolean active,
        LocalDateTime createdAt
) {}
