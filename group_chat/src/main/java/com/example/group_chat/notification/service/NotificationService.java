package com.example.group_chat.notification.service;

import com.example.group_chat.enums.NotificationType;
import com.example.group_chat.notification.dto.NotificationDto;
import com.example.group_chat.user.entity.User;

import java.util.List;

public interface NotificationService {

    void createNotification(User recipient, NotificationType type, String title, String message, Long referenceId);

    List<NotificationDto> getMyNotifications();

    long getUnreadCount();

    NotificationDto markAsRead(Long notificationId);
}