package com.example.group_chat.room.controller;

import com.example.group_chat.exception.ApiResponse;
import com.example.group_chat.room.dto.CreateRoomRequest;
import com.example.group_chat.room.dto.RoomMemberDto;
import com.example.group_chat.room.dto.RoomResponseDto;
import com.example.group_chat.room.service.RoomService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    public ResponseEntity<ApiResponse<RoomResponseDto>> createRoom(@Valid @RequestBody CreateRoomRequest request) {

        RoomResponseDto room = roomService.createRoom(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(room));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<RoomResponseDto>>> getMyRooms() {

        return ResponseEntity.ok(ApiResponse.success(roomService.getMyRooms()));
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<ApiResponse<RoomResponseDto>> getRoomDetails(
            @PathVariable Long roomId) {

        return ResponseEntity.ok(ApiResponse.success(roomService.getRoomDetails(roomId)));
    }

    @GetMapping("/{roomId}/members")
    public ResponseEntity<ApiResponse<List<RoomMemberDto>>> getRoomMembers(
            @PathVariable Long roomId) {

        return ResponseEntity.ok(ApiResponse.success(roomService.getRoomMembers(roomId)));
    }

    @DeleteMapping("/{roomId}/leave")
    public ResponseEntity<ApiResponse<Void>> leaveRoom(
            @PathVariable Long roomId) {

        roomService.leaveRoom(roomId);

        return ResponseEntity.ok(ApiResponse.success(null));
    }
}