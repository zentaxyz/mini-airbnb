package com.airbnbmini.booking;

import com.airbnbmini.auth.User;
import com.airbnbmini.booking.dto.BookingRequest;
import com.airbnbmini.booking.dto.BookingResponse;
import com.airbnbmini.common.ApiException;
import com.airbnbmini.room.Room;
import com.airbnbmini.room.RoomRepository;
import com.airbnbmini.room.RoomStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    private static final List<BookingStatus> BLOCKING_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    public BookingService(BookingRepository bookingRepository, RoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public BookingResponse createBooking(User guest, BookingRequest req) {
        Room room = roomRepository.findByIdWithHost(req.roomId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng."));

        if (room.getStatus() != RoomStatus.APPROVED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Phòng này hiện chưa mở cho thuê.");
        }
        if (room.getHost().getId().equals(guest.getId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Bạn không thể tự đặt phòng của chính mình.");
        }
        if (req.checkIn().isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ngày nhận phòng phải từ hôm nay trở đi.");
        }
        if (!req.checkOut().isAfter(req.checkIn())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ngày trả phòng phải sau ngày nhận phòng.");
        }
        if (req.numGuests() > room.getMaxGuests()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Số khách vượt quá sức chứa tối đa của phòng (" + room.getMaxGuests() + " khách).");
        }

        boolean overlapped = bookingRepository.existsOverlapping(
                room.getId(), req.checkIn(), req.checkOut(), BLOCKING_STATUSES, null);
        if (overlapped) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Phòng đã có người đặt trong khoảng ngày này. Vui lòng chọn ngày khác.");
        }

        int nights = (int) ChronoUnit.DAYS.between(req.checkIn(), req.checkOut());
        BigDecimal totalPrice = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setGuest(guest);
        booking.setCheckIn(req.checkIn());
        booking.setCheckOut(req.checkOut());
        booking.setNights(nights);
        booking.setNumGuests(req.numGuests());
        booking.setTotalPrice(totalPrice);
        booking.setStatus(BookingStatus.PENDING);
        booking.setNote(req.note() != null ? req.note().trim() : null);

        Booking saved = bookingRepository.save(booking);
        return BookingResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(Long guestId) {
        return bookingRepository.findByGuestIdWithDetails(guestId)
                .stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional
    public BookingResponse cancelByGuest(User guest, Long bookingId) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng."));

        if (!booking.getGuest().getId().equals(guest.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không thể hủy đơn đặt phòng của người khác.");
        }
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Chỉ có thể hủy đơn ở trạng thái chờ duyệt hoặc đã xác nhận.");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getHostBookings(Long hostId) {
        return bookingRepository.findByHostIdWithDetails(hostId)
                .stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional
    public BookingResponse confirmByHost(User host, Long bookingId) {
        Booking booking = findOwnedHostPendingBooking(host, bookingId);

        boolean overlapped = bookingRepository.existsOverlapping(
                booking.getRoom().getId(),
                booking.getCheckIn(),
                booking.getCheckOut(),
                List.of(BookingStatus.CONFIRMED),
                booking.getId());
        if (overlapped) {
            throw new ApiException(HttpStatus.CONFLICT, "Không thể duyệt vì đã có đơn khác được xác nhận trùng ngày.");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse rejectByHost(User host, Long bookingId) {
        Booking booking = findOwnedHostPendingBooking(host, bookingId);
        booking.setStatus(BookingStatus.REJECTED);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    private Booking findOwnedHostPendingBooking(User host, Long bookingId) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng."));

        if (!booking.getRoom().getHost().getId().equals(host.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Đơn này không thuộc phòng của bạn.");
        }
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Chỉ có thể xử lý đơn đang ở trạng thái chờ duyệt.");
        }
        return booking;
    }
}
