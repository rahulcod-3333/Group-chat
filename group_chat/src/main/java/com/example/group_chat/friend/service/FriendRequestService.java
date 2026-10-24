package com.example.group_chat.friend.service;

import com.example.group_chat.friend.dto.FriendRequestDto;

import java.util.List;

public interface FriendRequestService {

    FriendRequestDto sendRequest(Long recipientId);

    List<FriendRequestDto> getIncomingRequests();

    List<FriendRequestDto> getOutgoingRequests();

    FriendRequestDto acceptRequest(Long requestId);

    FriendRequestDto rejectRequest(Long requestId);

    FriendRequestDto cancelRequest(Long requestId);
}