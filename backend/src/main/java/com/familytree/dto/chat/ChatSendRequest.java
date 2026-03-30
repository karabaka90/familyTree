package com.familytree.dto.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChatSendRequest {

    @NotBlank
    @Size(max = 2000)
    private String content;
}
