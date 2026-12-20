package com.airbnbmini.review;

import com.airbnbmini.auth.User;
import com.airbnbmini.review.dto.ReviewRequest;
import com.airbnbmini.review.dto.ReviewResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/api/rooms/{roomId}/reviews")
    public List<ReviewResponse> listReviews(@PathVariable Long roomId) {
        return reviewService.listByRoom(roomId);
    }

    @PostMapping("/api/rooms/{roomId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse createReview(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long roomId,
            @Valid @RequestBody ReviewRequest request
    ) {
        return reviewService.createReview(currentUser, roomId, request);
    }

    @DeleteMapping("/api/reviews/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long reviewId
    ) {
        reviewService.deleteReview(currentUser, reviewId);
    }
}
