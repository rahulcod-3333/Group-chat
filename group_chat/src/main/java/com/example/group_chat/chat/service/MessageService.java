package com.example.group_chat.chat.service;

import com.example.group_chat.chat.dto.MessageDto;
import com.example.group_chat.chat.dto.MessageSendResult;
import com.example.group_chat.chat.dto.ReadReceiptDto;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MessageService {
    MessageSendResult sendMessage(Long roomId, Long senderId, UUID clientMessageId, String content);

    Page<MessageDto> getRoomMessages(Long roomId, Long userId, Pageable pageable);

    Page<MessageDto> getMessagesAfter(Long roomId, Long userId, Long afterMessageId, Pageable pageable);

    ReadReceiptDto markMessagesRead(Long roomId, Long userId, Long lastReadMessageId);

    List<ReadReceiptDto> getReadReceipts(Long roomId, Long messageId, Long userId);
}
