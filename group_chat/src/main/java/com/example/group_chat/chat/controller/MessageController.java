package com.example.group_chat.chat.controller;


import com.example.group_chat.chat.dto.MessageDto;
import com.example.group_chat.chat.service.MessageService;
import com.example.group_chat.exception.ApiResponse;
import com.example.group_chat.util.AppUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    @GetMapping("/{roomId}/messages")
    public ResponseEntity<ApiResponse<Page<MessageDto>>> getMessages(@PathVariable Long roomId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1) {
            throw new IllegalArgumentException(
                    "Page size must be positive"
            );
        }

        size = Math.min(size, 100);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        Long userId = AppUtils.getCurrentUsr().getId();

        Page<MessageDto> messages = messageService.getRoomMessages(roomId, userId, pageable);

        return ResponseEntity.ok(ApiResponse.success(messages));
    }
}
