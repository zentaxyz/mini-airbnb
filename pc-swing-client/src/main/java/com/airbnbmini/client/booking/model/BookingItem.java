package com.airbnbmini.client.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BookingItem(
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
        String status,
        String note,
        LocalDateTime createdAt
) {}
