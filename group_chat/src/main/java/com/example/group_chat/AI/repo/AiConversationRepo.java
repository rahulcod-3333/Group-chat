package com.example.group_chat.AI.repo;

import com.example.group_chat.AI.entity.AiConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Jpa21Utils;

public interface AiConversationRepo extends JpaRepository<AiConversation , Long> {
}
