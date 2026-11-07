package com.example.group_chat.room.repo;

import com.example.group_chat.enums.InvitationStatus;
import com.example.group_chat.room.entity.RoomInvitation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface RoomInvitationRepo extends JpaRepository<RoomInvitation ,Long> {
    List<RoomInvitation> findByRoom_IdAndReceiver_IdAndStatus(
            Long roomId,
            Long receiverId,
            InvitationStatus status
    );

    @EntityGraph(attributePaths = {"room", "sender", "receiver"})
    List<RoomInvitation> findByReceiver_IdAndStatusOrderByCreatedAtDesc(Long receiverId, InvitationStatus invitationStatus);


    @EntityGraph(attributePaths = {"room", "sender", "receiver"})
    List<RoomInvitation> findBySender_IdAndStatusOrderByCreatedAtDesc(Long senderId, InvitationStatus invitationStatus);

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
