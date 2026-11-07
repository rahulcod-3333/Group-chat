package com.example.group_chat.chat.service;

import com.example.group_chat.chat.dto.MessageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MessageService {
    MessageDto sendMessage(Long roomId , Long senderId , String content);
    Page<MessageDto> getRoomMessages(Long roomId, Long userId, Pageable pageable);
}
