package com.airbnbmini.host;

import com.airbnbmini.auth.User;
import com.airbnbmini.booking.BookingService;
import com.airbnbmini.booking.dto.BookingResponse;
import com.airbnbmini.room.RoomService;
import com.airbnbmini.room.dto.RoomRequest;
import com.airbnbmini.room.dto.RoomResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/host")
public class HostController {

    private final RoomService roomService;
    private final BookingService bookingService;

    public HostController(RoomService roomService, BookingService bookingService) {
        this.roomService = roomService;
        this.bookingService = bookingService;
    }

    @GetMapping("/rooms")
    public List<RoomResponse> getMyRooms(@AuthenticationPrincipal User currentUser) {
        return roomService.getRoomsByHost(currentUser.getId());
    }

    @PostMapping("/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse createRoom(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody RoomRequest request
    ) {
        return roomService.createRoom(currentUser, request);
    }

    @PutMapping("/rooms/{id}")
    public RoomResponse updateRoom(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id,
            @Valid @RequestBody RoomRequest request
    ) {
        return roomService.updateRoom(currentUser, id, request);
    }

    @PatchMapping("/rooms/{id}/visibility")
    public RoomResponse toggleRoomVisibility(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id
    ) {
        return roomService.toggleVisibility(currentUser, id);
    }

    @GetMapping("/bookings")
    public List<BookingResponse> getIncomingBookings(@AuthenticationPrincipal User currentUser) {
        return bookingService.getHostBookings(currentUser.getId());
    }

    @PatchMapping("/bookings/{id}/confirm")
    public BookingResponse confirmBooking(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id
    ) {
        return bookingService.confirmByHost(currentUser, id);
    }

    @PatchMapping("/bookings/{id}/reject")
    public BookingResponse rejectBooking(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id
    ) {
        return bookingService.rejectByHost(currentUser, id);
    }
}
