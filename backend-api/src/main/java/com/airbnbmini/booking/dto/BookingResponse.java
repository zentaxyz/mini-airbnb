package com.airbnbmini.booking.dto;

import com.airbnbmini.booking.Booking;
import com.airbnbmini.booking.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        Long roomId,
        String roomTitle,
        String roomCity,
        String roomThumbnailUrl,
        Long guestId,
        String guestName,
        String guestPhone,
        String hostName,
        LocalDate checkIn,
        LocalDate checkOut,
        int nights,
        int numGuests,
        BigDecimal totalPrice,
        BookingStatus status,
        String note,
        LocalDateTime createdAt
) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getRoom().getId(),
                b.getRoom().getTitle(),
                b.getRoom().getCity(),
                b.getRoom().getThumbnailUrl(),
                b.getGuest().getId(),
                b.getGuest().getFullName(),
                b.getGuest().getPhone(),
                b.getRoom().getHost().getFullName(),
                b.getCheckIn(),
                b.getCheckOut(),
                b.getNights(),
                b.getNumGuests(),
                b.getTotalPrice(),
                b.getStatus(),
                b.getNote(),
                b.getCreatedAt()
        );
    }
}
