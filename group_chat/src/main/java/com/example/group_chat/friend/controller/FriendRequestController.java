package com.example.group_chat.friend.controller;
import com.example.group_chat.exception.ApiResponse;
import com.example.group_chat.friend.dto.FriendRequestDto;
import com.example.group_chat.friend.service.FriendRequestService;
import com.example.group_chat.friend.service.FriendRequestServiceImpl;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/friend/request")
@RequiredArgsConstructor
public class FriendRequestController {
    private final FriendRequestService friendRequestService;

    @PostMapping("/{friendId}")
    public ResponseEntity<ApiResponse<FriendRequestDto>> sendRequest(@PathVariable Long friendId){
        return ResponseEntity.ok(ApiResponse.success(friendRequestService.sendRequest(friendId)));
    }

    @GetMapping("/incoming")
    public ResponseEntity<ApiResponse<List<FriendRequestDto>>> receiveRequest(){
        return ResponseEntity.ok(ApiResponse.success(friendRequestService.getIncomingRequests()));
    }

    @GetMapping("/outgoing")
    public ResponseEntity<ApiResponse<List<FriendRequestDto>>> getOutgoingRequests() {

        return ResponseEntity.ok(ApiResponse.success(friendRequestService.getOutgoingRequests()));
    }
    @PostMapping("/{requestId}/accept")
    public ResponseEntity<ApiResponse<FriendRequestDto>> acceptRequest(@PathVariable Long requestId) {

        return ResponseEntity.ok(ApiResponse.success(friendRequestService.acceptRequest(requestId)));
    }

    @PostMapping("/{requestId}/reject")
    public ResponseEntity<ApiResponse<FriendRequestDto>> rejectRequest(@PathVariable Long requestId) {

        return ResponseEntity.ok(ApiResponse.success(friendRequestService.rejectRequest(requestId)));
    }
    @DeleteMapping("/{requestId}")
    public ResponseEntity<ApiResponse<FriendRequestDto>> cancelRequest(@PathVariable Long requestId) {

        return ResponseEntity.ok(ApiResponse.success(friendRequestService.cancelRequest(requestId)));
    }
}
