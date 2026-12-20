package com.airbnbmini.client.room.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RoomItem(
        Long id,
        Long hostId,
        String hostName,
        String title,
        String roomType,
        String city,
        String district,
        String address,
        BigDecimal pricePerNight,
        int maxGuests,
        int bedrooms,
        int bathrooms,
        String thumbnailUrl,
        String status,
        double averageRating,
        long reviewCount,
        LocalDateTime createdAt
) {}
