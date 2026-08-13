package com.lctx9.techstore.service.chatbot.impl;

import com.lctx9.techstore.service.chatbot.ChatbotService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class ChatbotServiceImpl implements ChatbotService {

    private final ChatLanguageModel chatLanguageModel;
    private final ContentRetriever contentRetriever;

    private final Map<String, List<ChatMessage>> chatHistory = new ConcurrentHashMap<>();

    @Value("${app.ai.provider:mock}")
    private String provider;

    public ChatbotServiceImpl(ChatLanguageModel chatLanguageModel, ContentRetriever contentRetriever) {
        this.chatLanguageModel = chatLanguageModel;
        this.contentRetriever = contentRetriever;
    }

    @Override
    public String chat(String sessionId, String message) {
        if ("mock".equalsIgnoreCase(provider)) {
            return chatLanguageModel.generate(message);
        }

        List<Content> contents = contentRetriever.retrieve(Query.from(message));
        String retrievedInfo = contents.stream()
                .map(Content::textSegment)
                .map(segment -> segment != null ? segment.text() : "")
                .collect(Collectors.joining("\n"));

        String systemPrompt = String.format(
                "You are an e-commerce assistant for TechMart, a high-tech store. " +
                "Help the user find the best gadgets (Laptops, Phones, Accessories) using the context below.\n" +
                "Context (Product Database search results):\n" +
                "----\n" +
                "%s\n" +
                "----\n" +
                "Keep your answers polite, helpful, and concise. State prices clearly if they are in the context.",
                retrievedInfo.isEmpty() ? "No products matched the user query closely in the vector store." : retrievedInfo
        );

        List<ChatMessage> history = chatHistory.computeIfAbsent(sessionId, k -> new ArrayList<>());
        if (history.size() > 6) {
            history = new ArrayList<>(history.subList(history.size() - 6, history.size()));
        }

        List<ChatMessage> messages = new ArrayList<>();
        messages.add(SystemMessage.from(systemPrompt));
        messages.addAll(history);
        messages.add(UserMessage.from(message));

        AiMessage response = chatLanguageModel.generate(messages).content();

        history.add(UserMessage.from(message));
        history.add(response);
        chatHistory.put(sessionId, history);

        return response.text();
    }
}
