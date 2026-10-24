package com.example.group_chat.room.service;

import com.example.group_chat.room.dto.CreateRoomRequest;
import com.example.group_chat.room.dto.RoomResponseDto;

public interface RoomService {
    RoomResponseDto createRoom(CreateRoomRequest request);

}
