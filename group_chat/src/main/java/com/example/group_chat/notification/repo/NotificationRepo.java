package com.example.group_chat.notification.repo;

import com.example.group_chat.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepo extends JpaRepository<Notification , Long> {
}
