package com.airbnbmini.room;

import com.airbnbmini.auth.Role;
import com.airbnbmini.auth.User;
import com.airbnbmini.common.ApiException;
import com.airbnbmini.room.dto.RoomDetailResponse;
import com.airbnbmini.room.dto.RoomRequest;
import com.airbnbmini.room.dto.RoomResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomImageRepository roomImageRepository;

    public RoomService(RoomRepository roomRepository, RoomImageRepository roomImageRepository) {
        this.roomRepository = roomRepository;
        this.roomImageRepository = roomImageRepository;
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> searchApproved(
            String city,
            String keyword,
            RoomType roomType,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer guests
    ) {
        return roomRepository.searchApprovedRooms(city, keyword, roomType, minPrice, maxPrice, guests)
                .stream()
                .map(RoomResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getApprovedCities() {
        return roomRepository.findDistinctApprovedCities();
    }

    @Transactional(readOnly = true)
    public RoomDetailResponse getDetail(Long roomId, User currentUser) {
        Room room = roomRepository.findByIdWithHost(roomId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng."));

        boolean isAdmin = currentUser != null && currentUser.getRole() == Role.ADMIN;
        boolean isOwner = currentUser != null && room.getHost().getId().equals(currentUser.getId());
        if (room.getStatus() != RoomStatus.APPROVED && !isAdmin && !isOwner) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Phòng này hiện không khả dụng.");
        }

        List<String> images = roomImageRepository.findByRoomIdOrderBySortOrderAsc(roomId)
                .stream()
                .map(RoomImage::getImageUrl)
                .toList();
        return RoomDetailResponse.from(room, images);
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> getRoomsByHost(Long hostId) {
        return roomRepository.findByHostIdWithHost(hostId)
                .stream()
                .map(RoomResponse::from)
                .toList();
    }

    @Transactional
    public RoomResponse createRoom(User host, RoomRequest req) {
        Room room = new Room();
        room.setHost(host);
        applyRequest(room, req);
        room.setStatus(RoomStatus.PENDING); // Cho Admin duyet
        Room saved = roomRepository.save(room);
        return RoomResponse.from(saved);
    }

    @Transactional
    public RoomResponse updateRoom(User host, Long roomId, RoomRequest req) {
        Room room = findOwnedRoom(host, roomId);
        applyRequest(room, req);
        Room saved = roomRepository.save(room);
        return RoomResponse.from(saved);
    }

    @Transactional
    public RoomResponse toggleVisibility(User host, Long roomId) {
        Room room = findOwnedRoom(host, roomId);
        if (room.getStatus() == RoomStatus.APPROVED) {
            room.setStatus(RoomStatus.HIDDEN);
        } else if (room.getStatus() == RoomStatus.HIDDEN) {
            room.setStatus(RoomStatus.APPROVED);
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Chỉ có thể ẩn/hiện phòng đã được Admin duyệt (trạng thái hiện tại: " + room.getStatus() + ").");
        }
        return RoomResponse.from(roomRepository.save(room));
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> getAllForAdmin(RoomStatus status) {
        return roomRepository.findAllByOptionalStatus(status)
                .stream()
                .map(RoomResponse::from)
                .toList();
    }

    @Transactional
    public RoomResponse updateStatusByAdmin(Long roomId, RoomStatus newStatus) {
        Room room = roomRepository.findByIdWithHost(roomId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng."));
        room.setStatus(newStatus);
        return RoomResponse.from(roomRepository.save(room));
    }

    private Room findOwnedRoom(User host, Long roomId) {
        Room room = roomRepository.findByIdWithHost(roomId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng."));
        if (!room.getHost().getId().equals(host.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không phải chủ của phòng này.");
        }
        return room;
    }

    private void applyRequest(Room room, RoomRequest req) {
        room.setTitle(req.title().trim());
        room.setDescription(req.description() != null ? req.description().trim() : null);
        room.setRoomType(req.roomType());
        room.setCity(req.city().trim());
        room.setDistrict(req.district() != null ? req.district().trim() : null);
        room.setAddress(req.address().trim());
        room.setPricePerNight(req.pricePerNight());
        room.setMaxGuests(req.maxGuests());
        room.setBedrooms(req.bedrooms());
        room.setBathrooms(req.bathrooms());
        room.setAmenities(req.amenities() != null ? req.amenities().trim() : null);
        room.setThumbnailUrl(req.thumbnailUrl() != null ? req.thumbnailUrl().trim() : null);
    }
}
