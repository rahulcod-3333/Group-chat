package com.example.group_chat.room.service;

import com.example.group_chat.enums.AiPersonality;
import com.example.group_chat.enums.RoomRole;
import com.example.group_chat.enums.RoomStatus;
import com.example.group_chat.exception.BadRequestException;
import com.example.group_chat.exception.ResourceNotFoundException;
import com.example.group_chat.room.dto.CreateRoomRequest;
import com.example.group_chat.room.dto.RoomMemberDto;
import com.example.group_chat.room.dto.RoomResponseDto;
import com.example.group_chat.room.entity.Room;
import com.example.group_chat.room.entity.RoomMembers;
import com.example.group_chat.room.repo.RoomMemberCount;
import com.example.group_chat.room.repo.RoomMemberRepo;
import com.example.group_chat.room.repo.RoomRepository;
import com.example.group_chat.user.entity.User;
import com.example.group_chat.user.repo.UserRepository;
import com.example.group_chat.util.AppUtils;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService{

    private final RoomRepository roomRepository;
    private final RoomMemberRepo roomMemberRepo;
    private final UserRepository userRepository;

    private final ModelMapper mapper;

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

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponseDto> getMyRooms() {

        Long userId = AppUtils.getCurrentUsr().getId();

        List<RoomMembers> memberships = roomMemberRepo.findByUser_IdAndLeftAtIsNullOrderByJoinedAtDesc(userId);

        List<Room> rooms = memberships.stream()
                .map(RoomMembers::getRoom)
                .toList();

        if (rooms.isEmpty()) {
            return List.of();
        }

        List<Long> roomIds = rooms.stream()
                .map(Room::getId)
                .toList();

        Map<Long, Long> memberCounts =
                roomMemberRepo
                        .countActiveMembersByRoomIds(roomIds)
                        .stream()
                        .collect(Collectors.toMap(
                                RoomMemberCount::getRoomId,
                                RoomMemberCount::getMemberCount
                        ));

        return rooms.stream()
                .map(room -> mapper.map(room , RoomResponseDto.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponseDto getRoomDetails(Long roomId) {

        Long userId = AppUtils.getCurrentUsr().getId();

        RoomMembers membership = roomMemberRepo
                .findByRoom_IdAndUser_IdAndLeftAtIsNull(
                        roomId,
                        userId
                )
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "You are not an active member of this room"
                        )
                );

        Room room = membership.getRoom();

        long memberCount =
                roomMemberRepo.countByRoom_IdAndLeftAtIsNull(roomId);

        return mapper.map(room, RoomResponseDto.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomMemberDto> getRoomMembers(Long roomId) {

        Long userId = AppUtils.getCurrentUsr().getId();

        roomMemberRepo.findByRoom_IdAndUser_IdAndLeftAtIsNull(roomId, userId)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "You are not an active member of this room"
                        )
                );

        return roomMemberRepo.findByRoom_IdAndLeftAtIsNullOrderByJoinedAtAsc(roomId)
                .stream()
                .map(membership -> mapper.map(membership , RoomMemberDto.class))
                .toList();
    }
    @Override
    @Transactional
    public void leaveRoom(Long roomId) {

        Long userId = AppUtils.getCurrentUsr().getId();

        RoomMembers membership = roomMemberRepo.findByRoom_IdAndUser_IdAndLeftAtIsNull(roomId,userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Active room membership not found"
                        )
                );

        if (membership.getRole() == RoomRole.OWNER) {
            throw new BadRequestException(
                    "The room owner cannot leave without "
                            + "transferring ownership or closing the room"
            );
        }

        membership.setLeftAt(LocalDateTime.now(ZoneOffset.UTC));
        roomMemberRepo.save(membership);
    }
}
