package com.example.group_chat.user.dto;

import com.example.group_chat.enums.GlobalRole;
import com.example.group_chat.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {
    private Long id;

    private String name;

    private String email;

    private String bio;

    private String profileImageUrl;

    private UserStatus status;

    private Set<GlobalRole> roles;

    private LocalDateTime createdAt;
}
