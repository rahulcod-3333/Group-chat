package com.example.group_chat.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReadReceiptDto {

    private Long roomId;

    private Long userId;

    private String userName;

    private Long lastReadMessageId;

    private LocalDateTime lastReadAt;
}