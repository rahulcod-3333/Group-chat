package com.example.group_chat.notification.dto;

import com.example.group_chat.enums.NotificationType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {

    private Long id;

    private NotificationType type;

    private String title;

    private String message;

    private Long referenceId;

    private boolean read;

    private LocalDateTime createdAt;

    private LocalDateTime readAt;
}