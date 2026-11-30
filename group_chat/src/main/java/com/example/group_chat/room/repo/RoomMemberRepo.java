package com.example.group_chat.room.repo;

import com.example.group_chat.room.entity.RoomMembers;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoomMemberRepo extends JpaRepository<RoomMembers , Long> {
    @EntityGraph(attributePaths = {"user"})
    Optional<RoomMembers> findByRoom_IdAndUser_Id(
            Long roomId,
            Long userId
    );
    boolean existsByRoom_IdAndUser_IdAndLeftAtIsNull(Long roomId, Long recipientId);

    long countByRoom_IdAndLeftAtIsNull(Long roomId);

    @EntityGraph(attributePaths = {"room", "room.owner"})
    List<RoomMembers> findByUser_IdAndLeftAtIsNullOrderByJoinedAtDesc(
            Long userId
    );

    @EntityGraph(attributePaths = {"room", "room.owner"})
    Optional<RoomMembers> findByRoom_IdAndUser_IdAndLeftAtIsNull(
            Long roomId,
            Long userId
    );

    @EntityGraph(attributePaths = {"user"})
    List<RoomMembers> findByRoom_IdAndLeftAtIsNullOrderByJoinedAtAsc(
            Long roomId
    );
    @Query("""
    SELECT rm.room.id AS roomId,
           COUNT(rm.id) AS memberCount
    FROM RoomMembers rm
    WHERE rm.leftAt IS NULL
      AND rm.room.id IN :roomIds
    GROUP BY rm.room.id
    """)
    List<RoomMemberCount> countActiveMembersByRoomIds(
            @Param("roomIds") List<Long> roomIds
    );
    @EntityGraph(attributePaths = {"user"})
    List<RoomMembers> findByRoom_IdAndLastReadMessageIdGreaterThanEqualAndLeftAtIsNull(
            Long roomId,
            Long messageId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT rm
    FROM RoomMembers rm
    JOIN FETCH rm.user
    WHERE rm.room.id = :roomId
      AND rm.user.id = :userId
      AND rm.leftAt IS NULL
    """)
    Optional<RoomMembers> findActiveMembershipForUpdate(
            @Param("roomId") Long roomId,
            @Param("userId") Long userId
    );


}
