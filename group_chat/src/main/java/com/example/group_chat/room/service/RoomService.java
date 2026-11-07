package com.example.group_chat.room.service;

import com.example.group_chat.room.dto.CreateRoomRequest;
import com.example.group_chat.room.dto.RoomMemberDto;
import com.example.group_chat.room.dto.RoomResponseDto;
import java.util.*;

public interface RoomService {
    RoomResponseDto createRoom(CreateRoomRequest request);

    List<RoomResponseDto> getMyRooms();

    RoomResponseDto getRoomDetails(Long roomId);

    List<RoomMemberDto> getRoomMembers(Long roomId);

    void leaveRoom(Long roomId);

}
