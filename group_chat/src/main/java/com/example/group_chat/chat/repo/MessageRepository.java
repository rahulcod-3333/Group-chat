package com.example.group_chat.chat.repo;

import com.example.group_chat.chat.entity.Message;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message ,Long> {
     @EntityGraph(attributePaths = {"sender", "room"})
     Page<Message> findByRoom_Id(Long roomId, Pageable page);


     @EntityGraph(attributePaths = {"sender", "room"})
     Page<Message> findByRoom_IdAndIdGreaterThan(
             Long roomId,
             Long afterMessageId,
             Pageable pageable
     );

     Optional<Message> findByRoom_IdAndSender_IdAndClientMessageId(
             Long roomId,
             Long senderId,
             UUID clientMessageId
     );

     Optional<Message> findByIdAndRoom_Id(
             Long messageId,
             Long roomId
     );
}
