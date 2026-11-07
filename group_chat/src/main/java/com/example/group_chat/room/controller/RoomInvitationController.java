package com.example.group_chat.room.controller;

import com.example.group_chat.exception.ApiResponse;
import com.example.group_chat.room.dto.RoomInvitationDto;
import com.example.group_chat.room.service.RoomInvitationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
public class RoomInvitationController {

    private final RoomInvitationService roomInvitationService;

    @PostMapping("/{roomId}/invitations/{receiverId}")
    public ResponseEntity<ApiResponse<RoomInvitationDto>> sendInvitation(@PathVariable Long roomId, @PathVariable Long receiverId) {

        RoomInvitationDto invitation = roomInvitationService.sendInvitation(roomId, receiverId);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(invitation));
    }

    @GetMapping("/invitations/incoming")
    public ResponseEntity<ApiResponse<List<RoomInvitationDto>>> getIncomingInvitations() {

        return ResponseEntity.ok(ApiResponse.success(roomInvitationService.allIncomingInvitations()));

    }

    @GetMapping("/invitations/outgoing")
    public ResponseEntity<ApiResponse<List<RoomInvitationDto>>> getOutgoingInvitations() {

        return ResponseEntity.ok(ApiResponse.success(roomInvitationService.allOutgoingInvitation()));
    }

    @PostMapping("/invitations/{invitationId}/accept")
    public ResponseEntity<ApiResponse<RoomInvitationDto>> acceptInvitation(@PathVariable Long invitationId) {

        return ResponseEntity.ok(ApiResponse.success(roomInvitationService.acceptInvitation(invitationId)));
    }

    @PostMapping("/invitations/{invitationId}/reject")
    public ResponseEntity<ApiResponse<RoomInvitationDto>> rejectInvitation(@PathVariable Long invitationId) {

        return ResponseEntity.ok(ApiResponse.success(roomInvitationService.rejectInvitation(invitationId)));
    }
}
