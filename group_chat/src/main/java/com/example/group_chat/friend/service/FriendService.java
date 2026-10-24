package com.example.group_chat.friend.service;

import com.example.group_chat.friend.dto.FriendDto;

import java.util.List;

public interface FriendService {
    List<FriendDto> getMyFriends();

    void unfriend(Long friendId);
}
