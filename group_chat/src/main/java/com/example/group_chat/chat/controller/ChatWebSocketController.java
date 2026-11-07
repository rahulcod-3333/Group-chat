package com.example.group_chat.chat.controller;

import com.example.group_chat.chat.dto.MessageDto;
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

    @MessageMapping("/rooms/{roomId}/messages")
    public void sendMessage(@DestinationVariable Long roomId, @Valid @Payload SendMessage request,
            Principal principal) {

        // Get authenticated user from the STOMP connection.
        if (!(principal instanceof Authentication authentication) || !(authentication.getPrincipal() instanceof User user)) {
            throw new AccessDeniedException("User is not authenticated");
        }
        // Save the message in PostgreSQL.
        MessageDto savedMessage = messageService.sendMessage(
                        roomId,
                        user.getId(),
                        request.getContent()
                );

        // Broadcast only after the service has successfully saved it.
        messagingTemplate.convertAndSend("/topic/rooms/" + roomId + "/messages", savedMessage);
    }
}