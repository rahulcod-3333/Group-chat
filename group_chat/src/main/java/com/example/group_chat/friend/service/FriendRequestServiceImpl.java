package com.example.group_chat.friend.service;

import com.example.group_chat.enums.FriendReqStatus;
import com.example.group_chat.exception.BadRequestException;
import com.example.group_chat.exception.ResourceNotFoundException;
import com.example.group_chat.friend.dto.FriendRequestDto;
import com.example.group_chat.friend.entity.FriendRequest;
import com.example.group_chat.friend.repo.FriendReqRepo;
import com.example.group_chat.friend.repo.UserGraphRepo;
import com.example.group_chat.user.entity.User;
import com.example.group_chat.user.repo.UserRepository;
import com.example.group_chat.util.AppUtils;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FriendRequestServiceImpl implements FriendRequestService{

    private final UserRepository userRepository;
    private final UserGraphRepo userGraphRepo;
    private final FriendReqRepo friendReqRepo;
    private final ModelMapper mapper;

    @Override
    @Transactional
    public FriendRequestDto sendRequest(Long recipientId) {
        User user = AppUtils.getCurrentUsr();
        User sender = findUser(user.getId());
        User recipient = findUser(recipientId);
        if (Objects.equals(sender.getId(), recipient.getId())) {
            throw new BadRequestException(
                    "You cannot send a friend request to yourself"
            );
        }
        if (userGraphRepo.areFriends(
                sender.getId(), recipient.getId())) {
            throw new BadRequestException(
                    "You are already friends with this user"
            );
        }
        boolean pendingOutGoing = friendReqRepo.existsBySender_IdAndRecipient_IdAndStatus(
                sender.getId(), recipient.getId(), FriendReqStatus.PENDING);
        if(pendingOutGoing){
            throw new BadRequestException(
                    "A friend request is already pending"
            );
        }
        boolean pendingIncoming = friendReqRepo.existsBySender_IdAndRecipient_IdAndStatus(
                sender.getId() , recipient.getId() , FriendReqStatus.PENDING);
        if(pendingIncoming){
            throw new BadRequestException(
                    "This user has already sent you a request. "
                            + "Accept or reject that request instead"
            );
        }
        FriendRequest request = FriendRequest.builder()
                .sender(sender)
                .recipient(recipient)
                .status(FriendReqStatus.PENDING)
                .build();
        FriendRequest friendRequest = friendReqRepo.save(request);
        return mapper.map(friendRequest , FriendRequestDto.class);
    }

    private User findUser(Long id) {
        return userRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("user with this id does not exist"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendRequestDto> getIncomingRequests() {
        Long userId = AppUtils.getCurrentUsr().getId();

        return friendReqRepo
                .findByRecipient_IdAndStatusOrderByCreatedAtDesc(
                        userId,
                        FriendReqStatus.PENDING
                )
                .stream()
                .map(request -> mapper.map(request , FriendRequestDto.class))
                .toList();

    }

    @Override
    public List<FriendRequestDto> getOutgoingRequests() {
        Long userId = AppUtils.getCurrentUsr().getId();

        return friendReqRepo
                .findBySender_IdAndStatusOrderByCreatedAtDesc(
                        userId,
                        FriendReqStatus.PENDING
                )
                .stream()
                .map(request -> mapper.map(request , FriendRequestDto.class))
                .toList();
    }



    @Override
    public FriendRequestDto acceptRequest(Long requestId) {
        User currentUser = AppUtils.getCurrentUsr();

        FriendRequest request = findRequest(requestId);

        if (!Objects.equals(request.getRecipient().getId(), currentUser.getId())) {

            throw new AccessDeniedException(
                    "You cannot accept someone else's request"
            );
        }

        ensurePending(request);

        Long senderId = request.getSender().getId();
        Long recipientId = request.getRecipient().getId();

        Boolean relationshipCreated = userGraphRepo.createFriendship(senderId, recipientId);

        if (!Boolean.TRUE.equals(relationshipCreated)) {
            throw new ResourceNotFoundException(
                    "Could not find both users in the friendship graph"
            );
        }

        request.setStatus(FriendReqStatus.ACCEPTED);
        FriendRequest friendRequest = friendReqRepo.save(request);
        return mapper.map(friendRequest , FriendRequestDto.class);
    }

    private void ensurePending(FriendRequest request) {
        if (request.getStatus() != FriendReqStatus.PENDING) {
            throw new BadRequestException(
                    "This friend request is no longer pending"
            );
        }
    }

    private FriendRequest findRequest(Long requestId) {
        return friendReqRepo.findById(requestId).orElseThrow(()->new ResourceNotFoundException("Friend request not found: " + requestId));
    }


    @Override
    @Transactional
    public FriendRequestDto rejectRequest(Long requestId) {
        User currentUser = AppUtils.getCurrentUsr();

        FriendRequest request = findRequest(requestId);

        if (!Objects.equals(request.getRecipient().getId(), currentUser.getId())) {

            throw new AccessDeniedException(
                    "You cannot reject someone else's request"
            );
        }

        ensurePending(request);
        request.setStatus(FriendReqStatus.REJECTED);
        FriendRequest friendRequest = friendReqRepo.save(request);
        return mapper.map(friendRequest , FriendRequestDto.class);
    }

    @Override
    public FriendRequestDto cancelRequest(Long requestId) {
        User currentUser = AppUtils.getCurrentUsr();

        FriendRequest request = findRequest(requestId);

        if (!Objects.equals(
                request.getRecipient().getId(),
                currentUser.getId())) {

            throw new AccessDeniedException(
                    "You cannot cancel someone else's request"
            );
        }

        ensurePending(request);

        request.setStatus(FriendReqStatus.CANCELLED);
        FriendRequest friendRequest = friendReqRepo.save(request);
        return mapper.map(friendRequest , FriendRequestDto.class);
    }
}
