package com.example.group_chat.chat.repo;

import com.example.group_chat.chat.message.Message;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message ,Long> {
}
