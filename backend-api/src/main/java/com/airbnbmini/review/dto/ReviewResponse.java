package com.airbnbmini.review.dto;

import com.airbnbmini.review.Review;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long roomId,
        Long userId,
        String userName,
        String userAvatarUrl,
        int rating,
        String comment,
        LocalDateTime createdAt
) {
    public static ReviewResponse from(Review rv) {
        return new ReviewResponse(
                rv.getId(),
                rv.getRoom().getId(),
                rv.getUser().getId(),
                rv.getUser().getFullName(),
                rv.getUser().getAvatarUrl(),
                rv.getRating(),
                rv.getComment(),
                rv.getCreatedAt()
        );
    }
}
