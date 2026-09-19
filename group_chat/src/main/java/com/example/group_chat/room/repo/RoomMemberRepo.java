package com.example.group_chat.room.repo;

import com.example.group_chat.room.entity.RoomMembers;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomMemberRepo extends JpaRepository<RoomMembers , Long> {
}
