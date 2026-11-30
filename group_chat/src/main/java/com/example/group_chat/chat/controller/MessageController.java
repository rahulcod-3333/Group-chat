package com.example.group_chat.chat.controller;


import com.example.group_chat.chat.dto.MessageDto;
import com.example.group_chat.chat.dto.ReadReceiptDto;
import com.example.group_chat.chat.service.MessageService;
import com.example.group_chat.exception.ApiResponse;
import com.example.group_chat.exception.BadRequestException;
import com.example.group_chat.util.AppUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    @GetMapping("/{roomId}/messages")
    public ResponseEntity<ApiResponse<Page<MessageDto>>> getMessages(@PathVariable Long roomId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {

        if (page < 0 || size < 1) {
            throw new BadRequestException("Invalid pagination parameters");
        }
        size = Math.min(size, 100);

        Pageable pageable = PageRequest.of(page, size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        Long userId = AppUtils.getCurrentUsr().getId();

        Page<MessageDto> result = messageService.getRoomMessages(roomId, userId, pageable);

        return ResponseEntity.ok(
                ApiResponse.success(result)
        );
    }

    @GetMapping("/{roomId}/messages/sync")
    public ResponseEntity<ApiResponse<Page<MessageDto>>> syncMessages(@PathVariable Long roomId, @RequestParam(defaultValue = "0") Long afterMessageId, @RequestParam(defaultValue = "100") int size) {
        if (size < 1) {
            throw new BadRequestException(
                    "Page size must be positive"
            );
        }

        size = Math.min(size, 100);

        Long userId = AppUtils.getCurrentUsr().getId();

        Pageable pageable = PageRequest.of(0, size, Sort.by(Sort.Direction.ASC, "id"));

        Page<MessageDto> result =
                messageService.getMessagesAfter(roomId, userId, afterMessageId, pageable);

        return ResponseEntity.ok(
                ApiResponse.success(result)
        );
    }

    @GetMapping("/{roomId}/messages/{messageId}/read-receipts")
    public ResponseEntity<ApiResponse<List<ReadReceiptDto>>> getReadReceipts(@PathVariable Long roomId, @PathVariable Long messageId) {

        Long userId = AppUtils.getCurrentUsr().getId();

        return ResponseEntity.ok(ApiResponse.success(messageService.getReadReceipts(roomId, messageId, userId)));
    }
}
