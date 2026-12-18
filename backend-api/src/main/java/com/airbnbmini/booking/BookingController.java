package com.airbnbmini.booking;

import com.airbnbmini.auth.User;
import com.airbnbmini.booking.dto.BookingRequest;
import com.airbnbmini.booking.dto.BookingResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody BookingRequest request
    ) {
        return bookingService.createBooking(currentUser, request);
    }

    @GetMapping("/my")
    public List<BookingResponse> getMyBookings(@AuthenticationPrincipal User currentUser) {
        return bookingService.getMyBookings(currentUser.getId());
    }

    @PatchMapping("/{id}/cancel")
    public BookingResponse cancelBooking(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id
    ) {
        return bookingService.cancelByGuest(currentUser, id);
    }
}
