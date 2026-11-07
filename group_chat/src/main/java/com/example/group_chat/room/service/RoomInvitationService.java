package com.example.group_chat.room.service;

import com.example.group_chat.room.dto.RoomInvitationDto;

import java.util.List;

public interface RoomInvitationService {
    RoomInvitationDto sendInvitation(Long RoomId , Long recipientId);

    List<RoomInvitationDto> allIncomingInvitations();
    List<RoomInvitationDto> allOutgoingInvitation();
    RoomInvitationDto acceptInvitation(Long invitationId);
    RoomInvitationDto rejectInvitation(Long invitationId);
}
