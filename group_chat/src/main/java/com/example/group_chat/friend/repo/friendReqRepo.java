package com.example.group_chat.friend.repo;

import com.example.group_chat.friend.entity.FriendRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface friendReqRepo extends JpaRepository<FriendRequest , Long> {
}
