package com.example.group_chat.room.controller;

import com.example.group_chat.exception.ApiResponse;
import com.example.group_chat.room.dto.CreateRoomRequest;
import com.example.group_chat.room.dto.RoomResponseDto;
import com.example.group_chat.room.service.RoomService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    public ResponseEntity<ApiResponse<RoomResponseDto>> createRoom(@Valid @RequestBody CreateRoomRequest request) {

        RoomResponseDto room = roomService.createRoom(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(room));
    }
}