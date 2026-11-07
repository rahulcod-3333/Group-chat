package com.example.group_chat.chat.service;

import com.example.group_chat.chat.dto.MessageDto;
import com.example.group_chat.chat.entity.Message;
import com.example.group_chat.chat.repo.MessageRepository;
import com.example.group_chat.enums.RoomStatus;
import com.example.group_chat.exception.BadRequestException;
import com.example.group_chat.exception.ResourceNotFoundException;
import com.example.group_chat.room.entity.Room;
import com.example.group_chat.room.entity.RoomMembers;
import com.example.group_chat.room.repo.RoomMemberRepo;
import com.example.group_chat.room.repo.RoomRepository;
import com.example.group_chat.user.entity.User;
import com.example.group_chat.user.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService{

    private final RoomRepository roomRepository;
    private final RoomRepository roomRepo;
    private final RoomMemberRepo roomMemberRepo;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;
    private final ModelMapper mapper;

    @Override
    @Transactional
    public MessageDto sendMessage(Long roomId, Long senderId, String content) {
        if (content == null || content.isBlank()) {
            throw new BadRequestException(
                    "Message cannot be empty"
            );
        }
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Room not found"
                        )
                );

        if (room.getStatus() == RoomStatus.CLOSED) {
            throw new BadRequestException(
                    "Cannot send messages to a closed room"
            );
        }

        RoomMembers membership =
                roomMemberRepo
                        .findByRoom_IdAndUser_IdAndLeftAtIsNull(
                                roomId,
                                senderId
                        )
                        .orElseThrow(() ->
                                new AccessDeniedException(
                                        "You are not an active member "
                                                + "of this room"
                                )
                        );

        User sender = userRepository.findById(senderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );
        Message message = new Message();

        message.setRoom(room);
        message.setSender(sender);
        message.setContent(content.trim());

        Message savedMessage = messageRepository.save(message);
        return mapper.map(savedMessage , MessageDto.class);

    }


    @Override
    @Transactional(readOnly = true)
    public Page<MessageDto> getRoomMessages(Long roomId, Long userId, Pageable pageable) {
        if (!roomRepository.existsById(roomId)) {
            throw new ResourceNotFoundException(
                    "Room not found"
            );
        }
        roomMemberRepo
                .findByRoom_IdAndUser_IdAndLeftAtIsNull(
                        roomId,
                        userId
                )
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "You are not an active member "
                                        + "of this room"
                        )
                );
        return messageRepository.findByRoom_Id(roomId, pageable)
                .map(message -> mapper.map(message, MessageDto.class));
    }
}
