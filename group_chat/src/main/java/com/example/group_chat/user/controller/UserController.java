package com.example.group_chat.user.controller;

import com.example.group_chat.auth.dto.UserDto;
import com.example.group_chat.exception.ApiResponse;
import com.example.group_chat.user.dto.UpdateProfileRequest;
import com.example.group_chat.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(){
        return ResponseEntity.ok(ApiResponse.success(userService.getUserProfile()));
    }

    @PatchMapping("/usrId")
    public ResponseEntity<ApiResponse<UserDto>> updateProfile(@RequestBody
                                                                           UpdateProfileRequest updateProfileRequest){
        return ResponseEntity.ok(ApiResponse.success(userService.updateProfile(updateProfileRequest)));
    }
}
