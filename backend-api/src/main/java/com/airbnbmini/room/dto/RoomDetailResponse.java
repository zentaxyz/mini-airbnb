package com.airbnbmini.room.dto;

import com.airbnbmini.room.Room;
import com.airbnbmini.room.RoomStatus;
import com.airbnbmini.room.RoomType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public record RoomDetailResponse(
        Long id,
        Long hostId,
        String hostName,
        String hostPhone,
        String title,
        String description,
        RoomType roomType,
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
        RoomStatus status,
        double averageRating,
        long reviewCount,
        LocalDateTime createdAt
) {
    public static RoomDetailResponse from(Room r, List<String> images, double averageRating, long reviewCount) {
        List<String> amenityList = (r.getAmenities() == null || r.getAmenities().isBlank())
                ? List.of()
                : Arrays.stream(r.getAmenities().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        List<String> gallery = (images != null && !images.isEmpty())
                ? images
                : (r.getThumbnailUrl() != null && !r.getThumbnailUrl().isBlank()
                ? List.of(r.getThumbnailUrl())
                : List.of());

        double rounded = Math.round(averageRating * 10.0) / 10.0;
        return new RoomDetailResponse(
                r.getId(),
                r.getHost().getId(),
                r.getHost().getFullName(),
                r.getHost().getPhone(),
                r.getTitle(),
                r.getDescription(),
                r.getRoomType(),
                r.getCity(),
                r.getDistrict(),
                r.getAddress(),
                r.getPricePerNight(),
                r.getMaxGuests(),
                r.getBedrooms(),
                r.getBathrooms(),
                amenityList,
                r.getThumbnailUrl(),
                gallery,
                r.getStatus(),
                rounded,
                reviewCount,
                r.getCreatedAt()
        );
    }
}
