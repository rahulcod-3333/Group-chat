package com.example.group_chat.friend.dto;

import com.example.group_chat.enums.FriendReqStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FriendRequestDto {

    private Long id;

    private Long senderId;
    private String senderName;

    private Long recipientId;
    private String recipientName;

    private FriendReqStatus status;

    private LocalDateTime createdAt;
}