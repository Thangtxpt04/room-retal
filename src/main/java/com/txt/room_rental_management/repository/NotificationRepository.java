package com.txt.room_rental_management.repository;

import com.txt.room_rental_management.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalTime;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByTargetTypeAndTargetId(Notification.TargetType targetType, Long targetId);
    List<Notification> findByTargetType(Notification.TargetType targetType);

    @Query("SELECT n FROM Notification n WHERE n.expiresAt IS NULL OR n.expiresAt > :currentTime")
    List<Notification> findByCurrentTime(@Param("currentTime") LocalTime currentTime);

    @Query("""
        SELECT n FROM Notification n WHERE n.isUrgent = true AND 
        n.expiresAt IS NULL OR n.expiresAt > :currentTime
                    """)
    List<Notification> findByUrgent(@Param("currentTime") LocalTime currentTime);
}
