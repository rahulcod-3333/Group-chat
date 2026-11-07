package com.example.group_chat.notification.repo;

import com.example.group_chat.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationRepo extends JpaRepository<Notification , Long> {
    List<Notification> findByUser_IdOrderByCreatedAtDesc(Long userId);

    Optional<Notification> findByIdAndUser_Id(Long notificationId, Long userId);

    @Query("""
        SELECT COUNT(n)
        FROM Notification n
        WHERE n.user.id = :userId
          AND n.isRead = false
        """)
    Long countUnreadByUserId(@Param("userId") Long userId);
}
