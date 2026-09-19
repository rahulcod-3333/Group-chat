package com.example.group_chat.room.repo;

import com.example.group_chat.room.entity.RoomInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomInvitationRepo extends JpaRepository<RoomInvitation ,Long> {
}
