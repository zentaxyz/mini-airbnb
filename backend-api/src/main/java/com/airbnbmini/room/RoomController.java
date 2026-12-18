package com.airbnbmini.room;

import com.airbnbmini.auth.User;
import com.airbnbmini.room.dto.RoomDetailResponse;
import com.airbnbmini.room.dto.RoomResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public List<RoomResponse> searchRooms(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) RoomType roomType,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer guests
    ) {
        return roomService.searchApproved(city, keyword, roomType, minPrice, maxPrice, guests);
    }

    @GetMapping("/cities")
    public List<String> getCities() {
        return roomService.getApprovedCities();
    }

    @GetMapping("/{id}")
    public RoomDetailResponse getRoomDetail(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        return roomService.getDetail(id, currentUser);
    }
}
