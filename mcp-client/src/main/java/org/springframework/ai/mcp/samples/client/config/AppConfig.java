package org.springframework.ai.mcp.samples.client.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig {

    @Bean
    public ChatClient chatClientWithMemory(ChatClient.Builder chatClientBuilder,
                                           SyncMcpToolCallbackProvider syncMcpToolCallbackProvider) {
        return chatClientBuilder
                .defaultToolCallbacks(syncMcpToolCallbackProvider)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().build()).build())
                .build();
    }


    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                // Разрешаем CORS для всех эндпоинтов ("/**") и с любого origin ("*")
                // и для методов POST, GET, PUT, DELETE и т.д.
                registry.addMapping("/**")
                        .allowedOriginPatterns("*") // Или конкретный origin, например "http://localhost:3000"
                        .allowedMethods("*")
                        .allowedHeaders("*");
            }
        };
    }
}
