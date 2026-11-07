package com.example.group_chat.room.repo;

import com.example.group_chat.room.entity.Room;
import com.example.group_chat.room.entity.RoomInvitation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room ,  Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i
        FROM RoomInvitation i
        WHERE i.id = :invitationId
        """)
    Optional<RoomInvitation> findByIdForUpdate(
            @Param("invitationId") Long invitationId
    );
}
