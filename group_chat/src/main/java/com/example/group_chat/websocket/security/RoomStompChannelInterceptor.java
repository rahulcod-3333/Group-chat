package com.example.group_chat.websocket.security;

import com.example.group_chat.room.repo.RoomMemberRepo;
import com.example.group_chat.security.JwtService;
import com.example.group_chat.user.entity.User;
import com.example.group_chat.user.repo.UserRepository;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class RoomStompChannelInterceptor implements ChannelInterceptor {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RoomMemberRepo roomMemberRepo;

    private static final List<Pattern> SEND_DESTINATIONS = List.of(
            Pattern.compile("^/app/rooms/(\\d+)/messages$"),
            Pattern.compile("^/app/rooms/(\\d+)/read$")
    );

    private static final List<Pattern> SUBSCRIBE_DESTINATIONS = List.of(
            Pattern.compile("^/topic/rooms/(\\d+)/messages$"),
            Pattern.compile("^/topic/rooms/(\\d+)/read-receipts$")
    );

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();

        switch (command) {

            case CONNECT, STOMP ->
                    authenticateConnection(accessor);

            case SEND ->
                    authorizeRoomDestination(
                            accessor,
                            SEND_DESTINATIONS,
                            "send messages or read receipts"
                    );

            case SUBSCRIBE ->
                    authorizeRoomDestination(
                            accessor,
                            SUBSCRIBE_DESTINATIONS,
                            "subscribe to room updates"
                    );

            default -> {
                // Leave other commands unchanged.
            }

        }

        return message;
    }

    private void authenticateConnection(
            StompHeaderAccessor accessor) {

        String authorizationHeader = accessor.getFirstNativeHeader("Authorization");
        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {

            throw new MessageDeliveryException(
                    "Missing or invalid access token"
            );
        }
        String token = authorizationHeader.substring(7).trim();

        if (token.isBlank()) {
            throw new MessageDeliveryException("Access token is empty");
        }
        Claims claims;

        try {
            // Verifies signature and token expiration using JwtService.
            claims = jwtService.extractClaims(token);

        } catch (RuntimeException exception) {

            throw new MessageDeliveryException("Invalid or expired access token");
        }

        // A refresh token must never authenticate a WebSocket connection.
        if (!"access".equals(
                claims.get("type", String.class))) {

            throw new MessageDeliveryException("An access token is required");
        }

        Long userId = jwtService.getUserIdFromClaims(claims);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new MessageDeliveryException(
                                "Authenticated user not found"
                        )
                );

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        user.getAuthorities()
                );

        // Associate this authenticated user with the STOMP session.
        accessor.setUser(authentication);
    }

    private void authorizeRoomDestination(
            StompHeaderAccessor accessor,
            List<Pattern> allowedPatterns,
            String action) {

        String destination = accessor.getDestination();

        if (destination == null) {
            throw new MessageDeliveryException(
                    "Destination is required"
            );
        }

        Long roomId = null;

        for (Pattern pattern : allowedPatterns) {

            Matcher matcher = pattern.matcher(destination);

            if (matcher.matches()) {
                roomId = Long.parseLong(matcher.group(1));
                break;
            }
        }

        if (roomId == null) {
            throw new MessageDeliveryException(
                    "Unsupported messaging destination"
            );
        }

        User user = getAuthenticatedUser(accessor.getUser());

        boolean activeMember =
                roomMemberRepo.existsByRoom_IdAndUser_IdAndLeftAtIsNull(
                        roomId,
                        user.getId()
                );

        if (!activeMember) {
            throw new MessageDeliveryException(
                    "You are not authorized to " + action
                            + " in this room"
            );
        }
    }

    private User getAuthenticatedUser(Principal principal) {

        if (!(principal instanceof Authentication authentication)
                || !(authentication.getPrincipal() instanceof User user)) {

            throw new MessageDeliveryException("User is not authenticated");
        }

        return user;
    }
}
