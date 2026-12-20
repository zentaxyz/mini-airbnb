package com.airbnbmini.client.review.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ReviewItem(
        Long id,
        Long roomId,
        Long userId,
        String userName,
        String userAvatarUrl,
        int rating,
        String comment,
        LocalDateTime createdAt
) {}
