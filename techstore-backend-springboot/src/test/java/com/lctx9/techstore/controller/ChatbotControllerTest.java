package com.lctx9.techstore.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lctx9.techstore.dto.request.chatbot.ChatMessageRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ChatbotControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void chat_ReturnsMockResponseSuccessfully() throws Exception {
        ChatMessageRequest request = new ChatMessageRequest();
        request.setMessage("Tìm cho tôi laptop dưới 20 triệu");
        request.setSessionId("test-session-id");

        mockMvc.perform(post("/api/v1/chatbot/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response", containsString("AI Chatbot của TechMart")))
                .andExpect(jsonPath("$.sessionId").value("test-session-id"));
    }
}
