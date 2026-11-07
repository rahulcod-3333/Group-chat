package com.example.group_chat.room.dto;

import com.example.group_chat.enums.RoomRole;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class RoomMemberDto {

    private Long userId;

    private String name;

    private String profileImageUrl;

    private RoomRole role;

    private LocalDateTime joinedAt;
}