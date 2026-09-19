package com.example.group_chat.room.repo;

import com.example.group_chat.room.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room ,  Long> {
}
