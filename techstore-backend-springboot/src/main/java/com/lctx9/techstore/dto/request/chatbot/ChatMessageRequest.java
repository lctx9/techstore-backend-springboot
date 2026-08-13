package com.lctx9.techstore.dto.request.chatbot;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatMessageRequest {
    @NotBlank(message = "Message is required")
    private String message;
    private String sessionId;
}
