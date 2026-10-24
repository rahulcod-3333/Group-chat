package com.example.group_chat.friend.repo;

import com.example.group_chat.enums.FriendReqStatus;
import com.example.group_chat.friend.entity.FriendRequest;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface FriendReqRepo extends JpaRepository<FriendRequest , Long> {

    @EntityGraph(attributePaths = {"sender", "recipient"})
    boolean existsBySender_IdAndRecipient_IdAndStatus(
            Long senderId,
            Long recipientId,
            FriendReqStatus status
    );

    List<FriendRequest>
    findByRecipient_IdAndStatusOrderByCreatedAtDesc(
            Long recipientId,
            FriendReqStatus status
    );

    List<FriendRequest>
    findBySender_IdAndStatusOrderByCreatedAtDesc(
            Long senderId,
            FriendReqStatus status
    );
}
