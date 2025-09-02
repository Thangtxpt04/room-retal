package com.txt.room_rental_management.repository;
import com.txt.room_rental_management.entity.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByBuildingId(Long buildingId);
    Page<Room> findByBuildingId(Long buildingId, Pageable pageable);
    Page<Room> findByStatus(Room.RoomStatus status, Pageable pageable);

    @Query("SELECT r FROM Room r WHERE r.building.id = :buildingId AND r.status = :status")
    Page<Room> findByBuildingIdAndStatus(@Param("buildingId") Long buildingId, @Param("status") Room.RoomStatus status, Pageable pageable);

    @Query("SELECT COUNT(r) FROM Room r where r.building.id = :buildingId")
    Long countByBuildingId(@Param("buildingId") Long buildingId);

    @Query("SELECT COUNT(r) FROM Room r where r.building.id = :buildingId AND r.status = :status")
    Long countByBuildingAndStatus(@Param("buildingId") Long buildingId, @Param("status") Room.RoomStatus status);

    boolean existsByBuildingIdAndRoomNumber(Long buildingId, String roomNumber);
    Optional<Room> findByBuildingIdAndRoomNumber(Long buildingId, String roomNumber);

    long countByBuildingIdAndStatus(Long buildingId, Room.RoomStatus status);
}
