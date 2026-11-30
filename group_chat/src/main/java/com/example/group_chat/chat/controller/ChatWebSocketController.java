package com.example.group_chat.chat.controller;

import com.example.group_chat.chat.dto.MarkReadRequest;
import com.example.group_chat.chat.dto.MessageSendResult;
import com.example.group_chat.chat.dto.ReadReceiptDto;
import com.example.group_chat.chat.dto.SendMessage;
import com.example.group_chat.chat.service.MessageService;
import com.example.group_chat.user.entity.User;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    // SEND MESSAGE
    @MessageMapping("/rooms/{roomId}/messages")
    public void sendMessage(
            @DestinationVariable Long roomId,
            @Valid @Payload SendMessage request,
            Principal principal) {

        User sender = getAuthenticatedUser(principal);

        MessageSendResult result = messageService.sendMessage(
                roomId,
                sender.getId(),
                request.getClientMessageId(),
                request.getContent()
        );

        // Broadcast only when a new message was persisted.
        if (result.isNewlyCreated()) {

            messagingTemplate.convertAndSend(
                    "/topic/rooms/" + roomId + "/messages",
                    result.getMessage()
            );
        }
    }

    // MARK MESSAGES AS READ
    @MessageMapping("/rooms/{roomId}/read")
    public void markMessagesRead(
            @DestinationVariable Long roomId,
            @Valid @Payload MarkReadRequest request,
            Principal principal) {

        User user = getAuthenticatedUser(principal);

        ReadReceiptDto receipt =
                messageService.markMessagesRead(
                        roomId,
                        user.getId(),
                        request.getLastReadMessageId()
                );

        messagingTemplate.convertAndSend(
                "/topic/rooms/" + roomId + "/read-receipts",
                receipt
        );
    }

    private User getAuthenticatedUser(Principal principal) {

        if (!(principal instanceof Authentication authentication)
                || !(authentication.getPrincipal() instanceof User user)) {

            throw new AccessDeniedException(
                    "User is not authenticated"
            );
        }

        return user;
    }
}