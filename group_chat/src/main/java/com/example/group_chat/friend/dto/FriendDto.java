package com.example.group_chat.friend.dto;

import com.example.group_chat.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FriendDto {

    private Long id;

    private String name;

    private String bio;

    private String profileImageUrl;

    private UserStatus status;
}