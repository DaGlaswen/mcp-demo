package org.springframework.ai.mcp.samples.client.controller;

import jakarta.annotation.Nonnull;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AIController {

    private static final Logger logger = LoggerFactory.getLogger(AIController.class);

    private final ChatClient chatClient;

    public AIController(@Qualifier("chatClientWithMemory") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping("/chat")
    public ResponseEntity<@NonNull ChatResponse> chat(@RequestBody ChatRequest request) {
        logger.info("Принят запрос {}", request);
        if (request.query() == null || request.query().isBlank()) {
            return ResponseEntity.badRequest().body(new ChatResponse("Текст запроса не был заполнен"));
        }

        String responseContent = chatClient.prompt(request.query()).call().content();
        logger.info("Отправляется ответ {}", responseContent);
        return ResponseEntity.ok(new ChatResponse(responseContent));
    }

    public record ChatRequest(String query) {}

    public record ChatResponse(String response) {}
}
