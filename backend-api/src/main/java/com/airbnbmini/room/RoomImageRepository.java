package com.airbnbmini.room;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoomImageRepository extends JpaRepository<RoomImage, Long> {
    List<RoomImage> findByRoomIdOrderBySortOrderAsc(Long roomId);
    void deleteByRoomId(Long roomId);
}
