package com.example.group_chat.friend.controller;


import com.example.group_chat.exception.ApiResponse;
import com.example.group_chat.friend.dto.FriendDto;
import com.example.group_chat.friend.service.FriendService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/friends")
@RequiredArgsConstructor
public class FriendController {
    private final FriendService friendService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<FriendDto>>> getMyFriends() {

        List<FriendDto> friends =
                friendService.getMyFriends();
        return ResponseEntity.ok(ApiResponse.success(friends));
    }

    @DeleteMapping("/{friendId}")
    public ResponseEntity<ApiResponse<Void>> unfriend(@PathVariable Long friendId) {

        friendService.unfriend(friendId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
