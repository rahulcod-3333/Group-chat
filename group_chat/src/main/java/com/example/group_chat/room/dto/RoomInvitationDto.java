package com.example.group_chat.room.dto;

import com.example.group_chat.enums.InvitationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RoomInvitationDto {
    private Long id;

    private Long roomId;
    private String roomName;

    private Long senderId;
    private String senderName;

    private Long receiverId;
    private String receiverName;

    private InvitationStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private LocalDateTime respondedAt;
}
