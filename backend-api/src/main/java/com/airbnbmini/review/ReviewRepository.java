package com.airbnbmini.review;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    interface RoomRatingSummary {
        Long getRoomId();
        Double getAvgRating();
        Long getReviewCount();
    }

    @Query("""
            SELECT rv FROM Review rv
            JOIN FETCH rv.user
            WHERE rv.room.id = :roomId
            ORDER BY rv.createdAt DESC
            """)
    List<Review> findByRoomIdWithUser(@Param("roomId") Long roomId);

    @Query("SELECT rv FROM Review rv JOIN FETCH rv.user WHERE rv.id = :id")
    Optional<Review> findByIdWithUser(@Param("id") Long id);

    boolean existsByRoomIdAndUserId(Long roomId, Long userId);

    @Query("""
            SELECT rv.room.id AS roomId,
                   AVG(CAST(rv.rating AS double)) AS avgRating,
                   COUNT(rv.id) AS reviewCount
            FROM Review rv
            WHERE rv.room.id IN :roomIds
            GROUP BY rv.room.id
            """)
    List<RoomRatingSummary> summarizeByRoomIds(@Param("roomIds") Collection<Long> roomIds);
}
