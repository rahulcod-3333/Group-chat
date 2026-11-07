package com.example.group_chat.chat.repo;

import com.example.group_chat.chat.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message ,Long> {
     @EntityGraph(attributePaths = {"sender", "room"})
     Page<Message> findByRoom_Id(Long roomId, Pageable page);

}
