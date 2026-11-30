package com.example.group_chat.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class SendMessage {
    @NotNull(message = "Client message ID is required")
    private UUID clientMessageId;

    @NotBlank(message = "Message cannot be empty")
    @Size(message = "Message is too long")
    private String content;
}
