package com.example.group_chat.user.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProfileRequest {

    private String name;

    @Size(
            max = 500,
            message = "Bio cannot exceed 500 characters"
    )
    private String bio;

    private String profileImageUrl;

}
