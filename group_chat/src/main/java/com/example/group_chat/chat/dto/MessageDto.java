package com.example.group_chat.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MessageDto {
    private Long id;

    private Long roomId;

    private Long senderId;

    private UUID clientMessageId;

    private String senderName;

    private String content;

    private LocalDateTime createdAt;
}
