package com.airbnbmini.review;

import com.airbnbmini.auth.Role;
import com.airbnbmini.auth.User;
import com.airbnbmini.booking.BookingRepository;
import com.airbnbmini.booking.BookingStatus;
import com.airbnbmini.common.ApiException;
import com.airbnbmini.review.dto.ReviewRequest;
import com.airbnbmini.review.dto.ReviewResponse;
import com.airbnbmini.room.Room;
import com.airbnbmini.room.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private static final List<BookingStatus> ELIGIBLE_STATUSES =
            List.of(BookingStatus.CONFIRMED, BookingStatus.COMPLETED);

    private final ReviewRepository reviewRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            RoomRepository roomRepository,
            BookingRepository bookingRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> listByRoom(Long roomId) {
        return reviewRepository.findByRoomIdWithUser(roomId)
                .stream()
                .map(ReviewResponse::from)
                .toList();
    }

    @Transactional
    public ReviewResponse createReview(User guest, Long roomId, ReviewRequest req) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng."));

        boolean hasStayed = bookingRepository.existsByRoomIdAndGuestIdAndStatusIn(
                roomId, guest.getId(), ELIGIBLE_STATUSES);
        if (!hasStayed) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Bạn chỉ có thể đánh giá sau khi có đơn đặt phòng được xác nhận hoặc hoàn thành.");
        }

        if (reviewRepository.existsByRoomIdAndUserId(roomId, guest.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Bạn đã đánh giá phòng này rồi.");
        }

        Review review = new Review();
        review.setRoom(room);
        review.setUser(guest);
        review.setRating(req.rating());
        review.setComment(req.comment().trim());

        Review saved = reviewRepository.save(review);
        return ReviewResponse.from(saved);
    }

    @Transactional
    public void deleteReview(User currentUser, Long reviewId) {
        Review review = reviewRepository.findByIdWithUser(reviewId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy bài đánh giá."));

        boolean isOwner = review.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền xóa bài đánh giá này.");
        }
        reviewRepository.delete(review);
    }
}
