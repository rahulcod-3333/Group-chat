package com.example.group_chat.chat.service;

import com.example.group_chat.chat.dto.MessageDto;
import com.example.group_chat.chat.dto.MessageSendResult;
import com.example.group_chat.chat.dto.ReadReceiptDto;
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

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import java.util.UUID;
import org.modelmapper.ModelMapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final RoomRepository roomRepository;
    private final RoomMemberRepo roomMemberRepo;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;
    private final ModelMapper mapper;

    @Override
    @Transactional
    public MessageSendResult sendMessage(
            Long roomId,
            Long senderId,
            UUID clientMessageId,
            String content) {

        if (clientMessageId == null) {
            throw new BadRequestException(
                    "Client message ID is required"
            );
        }

        if (content == null || content.isBlank()) {
            throw new BadRequestException(
                    "Message cannot be empty"
            );
        }

        String normalizedContent = content.trim();

        if (normalizedContent.length() > 5000) {
            throw new BadRequestException(
                    "Message cannot exceed 5000 characters"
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

        verifyActiveMembership(roomId, senderId);

        User sender = userRepository.findById(senderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        // Check whether this message was already saved.
        return messageRepository
                .findByRoom_IdAndSender_IdAndClientMessageId(
                        roomId,
                        senderId,
                        clientMessageId
                )
                .map(existingMessage -> {

                    if (!existingMessage.getContent()
                            .equals(normalizedContent)) {

                        throw new BadRequestException(
                                "Client message ID was already used for different content"
                        );
                    }


                    return new MessageSendResult(
                            toDto(existingMessage),
                            false
                    );
                })
                .orElseGet(() -> {

                    Message message = new Message();

                    message.setRoom(room);
                    message.setSender(sender);
                    message.setClientMessageId(clientMessageId);
                    message.setContent(normalizedContent);

                    Message saved = messageRepository.save(message);

                    return new MessageSendResult(
                            toDto(saved),
                            true
                    );
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MessageDto> getRoomMessages(
            Long roomId,
            Long userId,
            Pageable pageable) {

        verifyActiveMembership(roomId, userId);

        return messageRepository
                .findByRoom_Id(roomId, pageable)
                .map(this::toDto);
    }

    private RoomMembers verifyActiveMembership(
            Long roomId,
            Long userId) {

        return roomMemberRepo
                .findByRoom_IdAndUser_IdAndLeftAtIsNull(
                        roomId,
                        userId
                )
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "You are not an active member of this room"
                        )
                );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MessageDto> getMessagesAfter(
            Long roomId,
            Long userId,
            Long afterMessageId,
            Pageable pageable) {

        verifyActiveMembership(roomId, userId);

        if (afterMessageId == null || afterMessageId < 0) {
            throw new BadRequestException(
                    "Invalid message cursor"
            );
        }

        return messageRepository
                .findByRoom_IdAndIdGreaterThan(
                        roomId,
                        afterMessageId,
                        pageable
                )
                .map(this::toDto);
    }


    @Override
    @Transactional
    public ReadReceiptDto markMessagesRead(
            Long roomId,
            Long userId,
            Long lastReadMessageId) {

        if (lastReadMessageId == null || lastReadMessageId <= 0) {
            throw new BadRequestException(
                    "Invalid message ID"
            );
        }

        // Lock the membership row.
        RoomMembers membership =
                roomMemberRepo.findActiveMembershipForUpdate(
                        roomId,
                        userId
                ).orElseThrow(() ->
                        new AccessDeniedException(
                                "You are not an active member of this room"
                        )
                );

        // Verify that this message actually belongs to the room.
        messageRepository
                .findByIdAndRoom_Id(lastReadMessageId, roomId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Message does not belong to this room"
                        )
                );

        Long currentCursor = membership.getLastReadMessageId();

        // Read cursor should only move forward.
        if (currentCursor == null
                || lastReadMessageId > currentCursor) {

            membership.setLastReadMessageId(lastReadMessageId);

            membership.setLastReadAt(
                    LocalDateTime.now(ZoneOffset.UTC)
            );

            roomMemberRepo.save(membership);
        }

        return new ReadReceiptDto(
                roomId,
                userId,
                membership.getUser().getName(),
                membership.getLastReadMessageId(),
                membership.getLastReadAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReadReceiptDto> getReadReceipts(
            Long roomId,
            Long messageId,
            Long userId) {

        verifyActiveMembership(roomId, userId);

        Message message = messageRepository
                .findByIdAndRoom_Id(messageId, roomId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Message not found in this room"
                        )
                );

        return roomMemberRepo
                .findByRoom_IdAndLastReadMessageIdGreaterThanEqualAndLeftAtIsNull(
                        roomId,
                        messageId
                )
                .stream()
                .filter(membership ->
                        !Objects.equals(
                                membership.getUser().getId(),
                                message.getSender().getId()
                        )
                )
                .map(membership -> new ReadReceiptDto(
                        roomId,
                        membership.getUser().getId(),
                        membership.getUser().getName(),
                        membership.getLastReadMessageId(),
                        membership.getLastReadAt()
                ))
                .toList();
    }


    private MessageDto toDto(Message message) {

        MessageDto dto = mapper.map(
                message,
                MessageDto.class
        );

        // Explicitly map nested entity properties.
        dto.setRoomId(message.getRoom().getId());
        dto.setSenderId(message.getSender().getId());
        dto.setSenderName(message.getSender().getName());

        return dto;
    }
}