package com.example.group_chat.room.service;
import com.example.group_chat.enums.NotificationType;
import com.example.group_chat.notification.service.NotificationService;
import com.example.group_chat.enums.InvitationStatus;
import com.example.group_chat.enums.RoomRole;
import com.example.group_chat.enums.RoomStatus;
import com.example.group_chat.exception.BadRequestException;
import com.example.group_chat.exception.ResourceNotFoundException;
import com.example.group_chat.friend.repo.UserGraphRepo;
import com.example.group_chat.room.dto.RoomInvitationDto;
import com.example.group_chat.room.entity.Room;
import com.example.group_chat.room.entity.RoomInvitation;
import com.example.group_chat.room.entity.RoomMembers;
import com.example.group_chat.room.repo.RoomInvitationRepo;
import com.example.group_chat.room.repo.RoomMemberRepo;
import com.example.group_chat.room.repo.RoomRepository;
import com.example.group_chat.user.entity.User;
import com.example.group_chat.user.repo.UserRepository;
import com.example.group_chat.util.AppUtils;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RoomInvitationServiceImpl implements RoomInvitationService{
    private final RoomInvitationRepo roomInvitationRepo;
    private final RoomRepository roomRepository;
    private final RoomMemberRepo roomMemberRepo;
    private final UserRepository userRepository;
    private final UserGraphRepo userGraphRepo;
    private final ModelMapper mapper;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public RoomInvitationDto sendInvitation(Long roomId, Long receiverId) {
        Long senderId = AppUtils.getCurrentUsr().getId();
        if (Objects.equals(senderId, receiverId)) {
            throw new BadRequestException(
                    "You cannot invite yourself"
            );
        }
        User sender = userRepository.findById(senderId).orElseThrow(()-> new ResourceNotFoundException("sender with this id does not exist"));
        User receiver = userRepository.findById(receiverId).orElseThrow(()-> new ResourceNotFoundException("receiver with this id does not exist"));
        Room room = roomRepository.findById(roomId).orElseThrow(()-> new ResourceNotFoundException("Room with this id not exist"));
        if (room.getStatus() == RoomStatus.CLOSED) {
            throw new BadRequestException(
                    "Cannot invite users to a closed room"
            );
        }
        RoomMembers senderMembership =
                (RoomMembers) roomMemberRepo.findByRoom_IdAndUser_Id(
                        roomId, senderId
                ).orElseThrow(() ->
                        new AccessDeniedException(
                                "You are not a member of this room"
                        )
                );

        if (senderMembership.getLeftAt() != null) {
            throw new AccessDeniedException(
                    "You are no longer an active room member"
            );
        }
        RoomRole role = senderMembership.getRole();

        if (role != RoomRole.OWNER && role != RoomRole.ADMIN) {
            throw new AccessDeniedException(
                    "Only the owner or an admin can invite users"
            );
        }
        if (!userGraphRepo.areFriends(senderId, receiverId)) {
            throw new BadRequestException(
                    "You can invite only your friends"
            );
        }
        boolean alreadyMember =
                roomMemberRepo
                        .existsByRoom_IdAndUser_IdAndLeftAtIsNull(
                                roomId, receiverId
                        );

        if(alreadyMember){
            throw new BadRequestException("This user is already a member");
        }
        Integer maxMembers = room.getMaxMembers();
        if (maxMembers == null || maxMembers < 2) {
            throw new BadRequestException(
                    "Room capacity is not configured correctly"
            );
        }

        long currentMembers =
                roomMemberRepo.countByRoom_IdAndLeftAtIsNull(
                        roomId
                );

        if (currentMembers >= maxMembers) {
            throw new BadRequestException(
                    "The room has reached its member limit"
            );
        }
        LocalDateTime now = utcNow();

        List<RoomInvitation> existingPending =
                roomInvitationRepo
                        .findByRoom_IdAndReceiver_IdAndStatus(
                                roomId,
                                receiverId,
                                InvitationStatus.PENDING
                        );

        expirePendingInvitations(existingPending, now);
        boolean pendingExists = existingPending.stream()
                .anyMatch(invitation ->
                        invitation.getStatus()
                                == InvitationStatus.PENDING
                );

        if (pendingExists) {
            throw new BadRequestException(
                    "A pending invitation already exists"
            );
        }
        RoomInvitation invitation = new RoomInvitation();
        invitation.setRoom(room);
        invitation.setSender(sender);
        invitation.setReceiver(receiver);
        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setExpiresAt(now.plusDays(7));

        RoomInvitation savedInvitation = roomInvitationRepo.save(invitation);
        notificationService.createNotification(
                receiver,
                NotificationType.ROOM_INVITATION,
                "New room invitation",
                sender.getName()
                        + " invited you to join "
                        + room.getName(),
                savedInvitation.getId()
        );

        return mapper.map(savedInvitation , RoomInvitationDto.class);
    }

    public List<RoomInvitationDto> getIncomingRoomInvitation(){
        Long receiverId = AppUtils.getCurrentUsr().getId();
        List<RoomInvitation> invitations = roomInvitationRepo.findByReceiver_IdAndStatusOrderByCreatedAtDesc(
                receiverId,
                InvitationStatus.PENDING
        );
        expirePendingInvitations(invitations, utcNow());
        return invitations.stream()
                .filter(invitation ->
                        invitation.getStatus()
                                == InvitationStatus.PENDING
                )
                .map(invitation -> mapper.map(invitation , RoomInvitationDto.class))
                .toList();
    }

    private void expirePendingInvitations(List<RoomInvitation> existingPending, LocalDateTime now) {
        for (RoomInvitation invitation : existingPending) {
            if (invitation.getExpiresAt() != null
                    && !invitation.getExpiresAt().isAfter(now)) {

                invitation.setStatus(InvitationStatus.EXPIRED);
                invitation.setRespondedAt(now);
            }
        }

        roomInvitationRepo.saveAll(
                existingPending.stream()
                        .filter(invitation ->
                                invitation.getStatus()
                                        == InvitationStatus.EXPIRED
                        )
                        .toList()
        );
    }

    private LocalDateTime utcNow() {
        return LocalDateTime.now(ZoneOffset.UTC);

    }

    @Override
    @Transactional
    public List<RoomInvitationDto> allIncomingInvitations() {
        Long receiverId = AppUtils.getCurrentUsr().getId();

        List<RoomInvitation> invitations =
                roomInvitationRepo
                        .findByReceiver_IdAndStatusOrderByCreatedAtDesc(
                                receiverId,
                                InvitationStatus.PENDING
                        );

        expirePendingInvitations(invitations, utcNow());

        return invitations.stream()
                .filter(invitation ->
                        invitation.getStatus()
                                == InvitationStatus.PENDING
                )
                .map(invitation -> mapper.map(invitation , RoomInvitationDto.class))
                .toList();
    }

    @Override
    @Transactional
    public List<RoomInvitationDto> allOutgoingInvitation() {
        Long senderId = AppUtils.getCurrentUsr().getId();

        List<RoomInvitation> invitations =
                roomInvitationRepo
                        .findBySender_IdAndStatusOrderByCreatedAtDesc(
                                senderId,
                                InvitationStatus.PENDING
                        );

        expirePendingInvitations(invitations, utcNow());

        return invitations.stream()
                .filter(invitation ->
                        invitation.getStatus()
                                == InvitationStatus.PENDING
                )
                .map(invitation -> mapper.map(invitation , RoomInvitationDto.class))
                .toList();
    }


    @Override
    @Transactional
    public RoomInvitationDto acceptInvitation(Long invitationId) {
        Long currentUserId = AppUtils.getCurrentUsr().getId();

        // Lock invitation so it cannot be accepted concurrently twice.
        RoomInvitation invitation =
                roomInvitationRepo.findByIdForUpdate(invitationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Invitation not found"
                                )
                        );

        if (!Objects.equals(
                invitation.getReceiver().getId(),
                currentUserId)) {

            throw new AccessDeniedException(
                    "You cannot accept another user's invitation"
            );
        }

        if (invitation.getStatus()
                != InvitationStatus.PENDING) {
            throw new BadRequestException(
                    "This invitation is no longer pending"
            );
        }

        LocalDateTime now = utcNow();
        if (invitation.getExpiresAt() != null
                && !invitation.getExpiresAt().isAfter(now)) {

            invitation.setStatus(InvitationStatus.EXPIRED);
            invitation.setRespondedAt(now);
            roomInvitationRepo.saveAndFlush(invitation);
            return mapper.map(invitation , RoomInvitationDto.class);
        }

        Long roomId = invitation.getRoom().getId();
        // capacity checks for the same room.
        Room room = roomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Room not found"
                        )
                ).getRoom();

        if (room.getStatus() == RoomStatus.CLOSED) {
            throw new BadRequestException(
                    "This room is closed"
            );
        }

        if (roomMemberRepo
                .existsByRoom_IdAndUser_IdAndLeftAtIsNull(
                        roomId, currentUserId
                )) {
            throw new BadRequestException(
                    "You are already a member of this room"
            );
        }

        Integer maxMembers = room.getMaxMembers();

        if (maxMembers == null) {
            throw new BadRequestException(
                    "Room capacity is not configured"
            );
        }

        long currentMembers =
                roomMemberRepo.countByRoom_IdAndLeftAtIsNull(
                        roomId
                );

        if (currentMembers >= maxMembers) {
            throw new BadRequestException(
                    "The room has reached its member limit"
            );
        }

        User receiver = invitation.getReceiver();

        // If the user left previously, reactivate their old membership.
        RoomMembers membership =
                (RoomMembers) roomMemberRepo.findByRoom_IdAndUser_Id(
                        roomId, currentUserId
                ).orElse(null);

        if (membership == null) {
            membership = new RoomMembers();
            membership.setRoom(room);
            membership.setUser(receiver);
        }

        membership.setRole(RoomRole.MEMBER);
        membership.setLeftAt(null);
        membership.setJoinedAt(now);

        roomMemberRepo.save(membership);

        invitation.setStatus(InvitationStatus.ACCEPTED);
        invitation.setRespondedAt(now);

        RoomInvitation savedInvitation = roomInvitationRepo.save(invitation);
        notificationService.createNotification(
                invitation.getSender(),
                NotificationType.ROOM_INVITATION_ACCEPTED,
                "Room invitation accepted",
                invitation.getReceiver().getName()
                        + " accepted your invitation to "
                        + invitation.getRoom().getName(),
                invitation.getId()
        );
        return mapper.map(savedInvitation , RoomInvitationDto.class);
    }

    @Override
    @Transactional
    public RoomInvitationDto rejectInvitation(Long invitationId) {
        Long currentUserId = AppUtils.getCurrentUsr().getId();

        RoomInvitation invitation =
                roomInvitationRepo.findByIdForUpdate(invitationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Invitation not found"
                                )
                        );

        if (!Objects.equals(
                invitation.getReceiver().getId(),
                currentUserId)) {

            throw new AccessDeniedException(
                    "You cannot reject another user's invitation"
            );
        }

        if (invitation.getStatus()
                != InvitationStatus.PENDING) {
            throw new BadRequestException(
                    "This invitation is no longer pending"
            );
        }

        LocalDateTime now = utcNow();

        if (invitation.getExpiresAt() != null
                && !invitation.getExpiresAt().isAfter(now)) {

            invitation.setStatus(InvitationStatus.EXPIRED);
            invitation.setRespondedAt(now);

            return mapper.map(invitation , RoomInvitationDto.class);
        }

        invitation.setStatus(InvitationStatus.REJECTED);
        invitation.setRespondedAt(now);
        RoomInvitation savedInvitation = roomInvitationRepo.save(invitation);
        notificationService.createNotification(
                invitation.getSender(),
                NotificationType.ROOM_INVITATION_REJECTED,
                "Room invitation declined",
                invitation.getReceiver().getName()
                        + " declined your invitation to "
                        + invitation.getRoom().getName(),
                invitation.getId()
        );
        return mapper.map(savedInvitation, RoomInvitationDto.class);
    }

}
