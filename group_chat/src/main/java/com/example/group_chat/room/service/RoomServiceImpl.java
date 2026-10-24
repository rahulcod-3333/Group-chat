package com.example.group_chat.room.service;

import com.example.group_chat.enums.AiPersonality;
import com.example.group_chat.enums.RoomRole;
import com.example.group_chat.enums.RoomStatus;
import com.example.group_chat.exception.ResourceNotFoundException;
import com.example.group_chat.room.dto.CreateRoomRequest;
import com.example.group_chat.room.dto.RoomResponseDto;
import com.example.group_chat.room.entity.Room;
import com.example.group_chat.room.entity.RoomMembers;
import com.example.group_chat.room.repo.RoomMemberRepo;
import com.example.group_chat.room.repo.RoomRepository;
import com.example.group_chat.user.entity.User;
import com.example.group_chat.user.repo.UserRepository;
import com.example.group_chat.util.AppUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService{

    private final RoomRepository roomRepository;
    private final RoomMemberRepo roomMemberRepo;
    private final UserRepository userRepository;
    @Override
    @Transactional
    public RoomResponseDto createRoom(CreateRoomRequest request) {
        Long currUserId = AppUtils.getCurrentUsr().getId();

        User owner = userRepository.findById(currUserId).orElseThrow(()-> new ResourceNotFoundException("user with this id is not found"));
        Room room = Room.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(owner)
                .maxMembers(request.getMaxMembers())
                .privateRoom(request.isPrivateRoom())
                .aiEnabled(false)
                .status(RoomStatus.WAITING)
                .aiPersonality(AiPersonality.NONE)
                .build();
        Room savedRoom = roomRepository.save(room);

        RoomMembers members = RoomMembers.builder()
                .room(savedRoom)
                .role(RoomRole.OWNER)
                .user(owner)
                .build();

        roomMemberRepo.save(members);

        RoomResponseDto response = new RoomResponseDto();
        response.setId(savedRoom.getId());
        response.setName(savedRoom.getName());
        response.setDescription(savedRoom.getDescription());
        response.setOwnerId(owner.getId());
        response.setOwnerName(owner.getName());
        response.setMaxMembers(savedRoom.getMaxMembers());
        response.setCurrentMembers(1L);
        response.setPrivateRoom(savedRoom.isPrivateRoom());
        response.setStatus(savedRoom.getStatus());
        response.setAiEnabled(savedRoom.isAiEnabled());
        response.setAiPersonality(savedRoom.getAiPersonality());
        response.setCreatedAt(savedRoom.getCreatedAt());
        return response;
    }
}
