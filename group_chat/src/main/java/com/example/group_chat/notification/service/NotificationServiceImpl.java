package com.example.group_chat.notification.service;

import com.example.group_chat.enums.NotificationType;
import com.example.group_chat.exception.ResourceNotFoundException;
import com.example.group_chat.notification.dto.NotificationDto;
import com.example.group_chat.notification.entity.Notification;
import com.example.group_chat.notification.repo.NotificationRepo;
import com.example.group_chat.user.entity.User;
import com.example.group_chat.util.AppUtils;

import lombok.RequiredArgsConstructor;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.config.SmartInstantiationAwareBeanPostProcessor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ModelMap;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepo notificationRepo;
    private final ModelMapper mapper;


    @Override
    @Transactional
    public void createNotification(User recipient, NotificationType type, String title, String message, Long referenceId) {

        Notification notification = new Notification();

        notification.setUser(recipient);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReferenceId(referenceId);
        notification.setRead(false);

        notificationRepo.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getMyNotifications() {

        Long userId = AppUtils.getCurrentUsr().getId();

        return notificationRepo
                .findByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(notification -> mapper.map(notification , NotificationDto.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {

        Long userId = AppUtils.getCurrentUsr().getId();

        return notificationRepo.countUnreadByUserId(userId);
    }

    @Override
    @Transactional
    public NotificationDto markAsRead(Long notificationId) {

        Long userId = AppUtils.getCurrentUsr().getId();

        Notification notification = notificationRepo
                .findByIdAndUser_Id(notificationId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found"
                        )
                );

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(
                    LocalDateTime.now(ZoneOffset.UTC)
            );
            notificationRepo.save(notification);
        }
        return mapper.map(notification , NotificationDto.class);
    }

}