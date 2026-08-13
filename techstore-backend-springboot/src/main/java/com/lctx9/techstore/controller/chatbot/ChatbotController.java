package com.lctx9.techstore.controller.chatbot;

import com.lctx9.techstore.dto.request.chatbot.ChatMessageRequest;
import com.lctx9.techstore.dto.response.chatbot.ChatMessageResponse;
import com.lctx9.techstore.service.chatbot.ChatbotService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chatbot")
public class ChatbotController {

    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatMessageResponse> chat(@Valid @RequestBody ChatMessageRequest request) {
        String sessionId = request.getSessionId();
        if (sessionId == null || sessionId.trim().isEmpty()) {
            sessionId = UUID.randomUUID().toString();
        }

        String aiResponse = chatbotService.chat(sessionId, request.getMessage());
        return ResponseEntity.ok(ChatMessageResponse.builder()
                .response(aiResponse)
                .sessionId(sessionId)
                .build());
    }
}
