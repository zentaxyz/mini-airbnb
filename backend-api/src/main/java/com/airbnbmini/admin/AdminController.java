package com.airbnbmini.admin;

import com.airbnbmini.auth.Role;
import com.airbnbmini.auth.User;
import com.airbnbmini.auth.UserRepository;
import com.airbnbmini.auth.dto.UserDto;
import com.airbnbmini.booking.BookingRepository;
import com.airbnbmini.booking.BookingStatus;
import com.airbnbmini.common.ApiException;
import com.airbnbmini.room.RoomRepository;
import com.airbnbmini.room.RoomService;
import com.airbnbmini.room.RoomStatus;
import com.airbnbmini.room.dto.RoomResponse;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final RoomService roomService;

    public AdminController(
            UserRepository userRepository,
            RoomRepository roomRepository,
            BookingRepository bookingRepository,
            RoomService roomService
    ) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.roomService = roomService;
    }

    @GetMapping("/stats")
    public AdminStatsResponse getStats() {
        return new AdminStatsResponse(
                userRepository.count(),
                userRepository.countByRole(Role.HOST),
                userRepository.countByRole(Role.GUEST),
                roomRepository.count(),
                roomRepository.countByStatus(RoomStatus.PENDING),
                roomRepository.countByStatus(RoomStatus.APPROVED),
                bookingRepository.count(),
                bookingRepository.countByStatus(BookingStatus.PENDING),
                bookingRepository.countByStatus(BookingStatus.CONFIRMED),
                bookingRepository.sumConfirmedRevenue()
        );
    }

    @GetMapping("/users")
    public List<UserDto> listUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(UserDto::from)
                .toList();
    }

    @PatchMapping("/users/{id}/toggle-active")
    public UserDto toggleUserActive(
            @AuthenticationPrincipal User currentAdmin,
            @PathVariable Long id
    ) {
        if (currentAdmin.getId().equals(id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Không thể tự khóa tài khoản quản trị viên của chính mình.");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng."));
        user.setActive(!user.isActive());
        return UserDto.from(userRepository.save(user));
    }

    @GetMapping("/rooms")
    public List<RoomResponse> listRooms(@RequestParam(required = false) RoomStatus status) {
        return roomService.getAllForAdmin(status);
    }

    @PatchMapping("/rooms/{id}/approve")
    public RoomResponse approveRoom(@PathVariable Long id) {
        return roomService.updateStatusByAdmin(id, RoomStatus.APPROVED);
    }

    @PatchMapping("/rooms/{id}/reject")
    public RoomResponse rejectRoom(@PathVariable Long id) {
        return roomService.updateStatusByAdmin(id, RoomStatus.REJECTED);
    }
}
