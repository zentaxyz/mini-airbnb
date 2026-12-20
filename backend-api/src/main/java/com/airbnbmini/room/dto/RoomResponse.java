package com.airbnbmini.room.dto;

import com.airbnbmini.room.Room;
import com.airbnbmini.room.RoomStatus;
import com.airbnbmini.room.RoomType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RoomResponse(
        Long id,
        Long hostId,
        String hostName,
        String title,
        RoomType roomType,
        String city,
        String district,
        String address,
        BigDecimal pricePerNight,
        int maxGuests,
        int bedrooms,
        int bathrooms,
        String thumbnailUrl,
        RoomStatus status,
        double averageRating,
        long reviewCount,
        LocalDateTime createdAt
) {
    public static RoomResponse from(Room r) {
        return from(r, 0.0, 0L);
    }

    public static RoomResponse from(Room r, double averageRating, long reviewCount) {
        double rounded = Math.round(averageRating * 10.0) / 10.0;
        return new RoomResponse(
                r.getId(),
                r.getHost().getId(),
                r.getHost().getFullName(),
                r.getTitle(),
                r.getRoomType(),
                r.getCity(),
                r.getDistrict(),
                r.getAddress(),
                r.getPricePerNight(),
                r.getMaxGuests(),
                r.getBedrooms(),
                r.getBathrooms(),
                r.getThumbnailUrl(),
                r.getStatus(),
                rounded,
                reviewCount,
                r.getCreatedAt()
        );
    }
}
