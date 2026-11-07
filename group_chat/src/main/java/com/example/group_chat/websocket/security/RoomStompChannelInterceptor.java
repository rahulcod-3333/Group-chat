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

import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class RoomStompChannelInterceptor implements ChannelInterceptor {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RoomMemberRepo roomMemberRepo;

    private static final Pattern SEND_DESTINATION =
            Pattern.compile("^/app/rooms/(\\d+)/messages$");

    private static final Pattern SUBSCRIBE_DESTINATION =
            Pattern.compile("^/topic/rooms/(\\d+)/messages$");

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();

        switch (command) {

            case CONNECT, STOMP -> authenticateConnection(accessor);

            case SEND -> authorizeRoomDestination(
                    accessor,
                    SEND_DESTINATION,
                    "send messages"
            );

            case SUBSCRIBE -> authorizeRoomDestination(
                    accessor,
                    SUBSCRIBE_DESTINATION,
                    "subscribe to messages"
            );

            default -> {
                // Other STOMP commands are handled by the messaging infrastructure.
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
            Pattern destinationPattern,
            String action) {

        String destination = accessor.getDestination();

        if (destination == null) {
            throw new MessageDeliveryException(
                    "Destination is required"
            );
        }

        Matcher matcher =
                destinationPattern.matcher(destination);

        if (!matcher.matches()) {
            throw new MessageDeliveryException(
                    "Unsupported messaging destination"
            );
        }

        Long roomId;

        try {
            roomId = Long.parseLong(matcher.group(1));

        } catch (NumberFormatException exception) {

            throw new MessageDeliveryException(
                    "Invalid room ID"
            );
        }

        User user = getAuthenticatedUser(accessor.getUser());

        boolean isActiveMember = roomMemberRepo.existsByRoom_IdAndUser_IdAndLeftAtIsNull(
                                roomId,
                                user.getId()
                        );

        if (!isActiveMember) {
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
