package com.airbnbmini.client.room.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RoomDetail(
        Long id,
        Long hostId,
        String hostName,
        String hostPhone,
        String title,
        String description,
        String roomType,
        String city,
        String district,
        String address,
        BigDecimal pricePerNight,
        int maxGuests,
        int bedrooms,
        int bathrooms,
        List<String> amenities,
        String thumbnailUrl,
        List<String> images,
        String status,
        double averageRating,
        long reviewCount,
        LocalDateTime createdAt
) {}
