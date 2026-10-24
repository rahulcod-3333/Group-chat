package com.example.group_chat.user.service;

import com.example.group_chat.auth.dto.UserDto;
import com.example.group_chat.user.dto.UpdateProfileRequest;
import com.example.group_chat.user.entity.User;

public interface UserService {
    User getUserById(Long userId);

    UserDto getUserProfile();

    UserDto updateProfile(UpdateProfileRequest updateProfileRequest);
}
