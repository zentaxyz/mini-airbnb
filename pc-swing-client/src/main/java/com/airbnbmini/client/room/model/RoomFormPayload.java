package com.airbnbmini.client.room.model;

import java.math.BigDecimal;
import java.util.List;

public record RoomFormPayload(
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
        String amenities,
        String thumbnailUrl,
        List<String> galleryUrls
) {}
