package com.airbnbmini.room;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    @Query("""
            SELECT r FROM Room r
            JOIN FETCH r.host
            WHERE r.status = com.airbnbmini.room.RoomStatus.APPROVED
              AND (:city IS NULL OR :city = '' OR LOWER(r.city) LIKE LOWER(CONCAT('%', :city, '%')))
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(r.address) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(r.district) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:roomType IS NULL OR r.roomType = :roomType)
              AND (:minPrice IS NULL OR r.pricePerNight >= :minPrice)
              AND (:maxPrice IS NULL OR r.pricePerNight <= :maxPrice)
              AND (:guests IS NULL OR r.maxGuests >= :guests)
            ORDER BY r.createdAt DESC
            """)
    List<Room> searchApprovedRooms(
            @Param("city") String city,
            @Param("keyword") String keyword,
            @Param("roomType") RoomType roomType,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("guests") Integer guests
    );

    @Query("SELECT r FROM Room r JOIN FETCH r.host WHERE r.id = :id")
    Optional<Room> findByIdWithHost(@Param("id") Long id);

    @Query("SELECT r FROM Room r JOIN FETCH r.host WHERE r.host.id = :hostId ORDER BY r.createdAt DESC")
    List<Room> findByHostIdWithHost(@Param("hostId") Long hostId);

    @Query("SELECT r FROM Room r JOIN FETCH r.host WHERE (:status IS NULL OR r.status = :status) ORDER BY r.createdAt DESC")
    List<Room> findAllByOptionalStatus(@Param("status") RoomStatus status);

    @Query("SELECT DISTINCT r.city FROM Room r WHERE r.status = com.airbnbmini.room.RoomStatus.APPROVED ORDER BY r.city ASC")
    List<String> findDistinctApprovedCities();

    long countByStatus(RoomStatus status);
}
