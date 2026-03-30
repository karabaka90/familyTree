package com.familytree.dto.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChatNotifyRequest {

    @NotNull
    private Long targetUserId;

    @NotNull
    private Long targetTreeId;

    @NotBlank
    private String sourcePersonLabel;

    @NotBlank
    private String targetPersonLabel;
}
