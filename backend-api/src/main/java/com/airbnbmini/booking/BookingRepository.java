package com.airbnbmini.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Kiem tra trung lich: hai khoang [checkIn, checkOut) trung nhau khi
     * existing.checkIn < newCheckOut AND existing.checkOut > newCheckIn.
     * (Cho phep khach cu tra phong sang 5/5 va khach moi nhan phong chieu 5/5.)
     */
    @Query("""
            SELECT COUNT(b) > 0 FROM Booking b
            WHERE b.room.id = :roomId
              AND b.status IN :activeStatuses
              AND (:excludeBookingId IS NULL OR b.id <> :excludeBookingId)
              AND b.checkIn < :checkOut
              AND b.checkOut > :checkIn
            """)
    boolean existsOverlapping(
            @Param("roomId") Long roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("activeStatuses") Collection<BookingStatus> activeStatuses,
            @Param("excludeBookingId") Long excludeBookingId
    );

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.room r
            JOIN FETCH r.host
            JOIN FETCH b.guest
            WHERE b.guest.id = :guestId
            ORDER BY b.createdAt DESC
            """)
    List<Booking> findByGuestIdWithDetails(@Param("guestId") Long guestId);

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.room r
            JOIN FETCH r.host
            JOIN FETCH b.guest
            WHERE r.host.id = :hostId
            ORDER BY b.createdAt DESC
            """)
    List<Booking> findByHostIdWithDetails(@Param("hostId") Long hostId);

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.room r
            JOIN FETCH r.host
            JOIN FETCH b.guest
            WHERE b.id = :id
            """)
    Optional<Booking> findByIdWithDetails(@Param("id") Long id);

    boolean existsByRoomIdAndGuestIdAndStatusIn(Long roomId, Long guestId, Collection<BookingStatus> statuses);

    long countByStatus(BookingStatus status);

    @Query("""
            SELECT COALESCE(SUM(b.totalPrice), 0) FROM Booking b
            WHERE b.status IN (com.airbnbmini.booking.BookingStatus.CONFIRMED,
                               com.airbnbmini.booking.BookingStatus.COMPLETED)
            """)
    BigDecimal sumConfirmedRevenue();
}
