package com.example.group_chat.room.dto;

import com.example.group_chat.enums.AiPersonality;
import com.example.group_chat.enums.RoomRole;
import com.example.group_chat.enums.RoomStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoomResponseDto {

    private Long id;

    private String name;

    private String description;

    private Long ownerId;

    private String ownerName;

    private Integer maxMembers;

    private long currentMembers;

    private boolean privateRoom;

    private RoomStatus status;

    private boolean aiEnabled;

    private AiPersonality aiPersonality;

    private LocalDateTime createdAt;
}
}