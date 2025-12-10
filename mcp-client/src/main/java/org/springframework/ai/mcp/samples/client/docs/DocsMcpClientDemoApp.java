//package org.springframework.ai.mcp.samples.client.docs;
//
///*
// * Copyright 2025-2025 оригинальный автор или авторы.
// *
// * Лицензировано в соответствии с Apache License, версия 2.0 (the "License");
// * вы можете использовать этот файл только в соответствии с лицензией.
// * Вы можете получить копию лицензии по адресу
// *
// *      https://www.apache.org/licenses/LICENSE-2.0
// *
// * Если не указано иное в соответствии с действующим законодательством или согласовано в письменной форме,
// * программное обеспечение, распространяемое по лицензии,
// * распространяется на условиях "КАК ЕСТЬ", БЕЗ ГАРАНТИЙ ИЛИ УСЛОВИЙ ЛЮБОГО РОДА,
// * явных или подразумеваемых. См. лицензию для получения информации об условиях использования,
// * а также об ограничениях, установленных лицензией.
// */
//package org.springframework.ai.mcp.samples.client;
//
//import java.util.List;
//import java.util.Map;
//
//import io.modelcontextprotocol.spec.McpSchema;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import io.modelcontextprotocol.client.McpSyncClient;
//import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
//import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
//import io.modelcontextprotocol.spec.McpSchema.CompleteRequest;
//import io.modelcontextprotocol.spec.McpSchema.CompleteRequest.CompleteArgument;
//import io.modelcontextprotocol.spec.McpSchema.CompleteResult;
//import io.modelcontextprotocol.spec.McpSchema.GetPromptRequest;
//import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
//import io.modelcontextprotocol.spec.McpSchema.PromptReference;
//import io.modelcontextprotocol.spec.McpSchema.ReadResourceRequest;
//import io.modelcontextprotocol.spec.McpSchema.ResourceReference;
//
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.context.annotation.Bean;
//
//@SpringBootApplication
//public class DocsMcpClientDemoApp {
//
//    private static final Logger logger = LoggerFactory.getLogger(DocsMcpClientDemoApp.class);
//
//    public static void main(String[] args) {
//        SpringApplication.run(DocsMcpClientDemoApp.class, args).close();
//    }
//
//    @Bean
//    public CommandLineRunner predefinedQuestions(
//            List<McpSyncClient> mcpClients) {
//
//        return args -> {
//
//            for (McpSyncClient mcpClient : mcpClients) {
//                logger.info("MCP Client: {}", mcpClient.getClientInfo());
//
//                logger.info("ТУЛЫ: {}", mcpClient.listTools());
//                logger.info("РЕСУРСЫ: {}", mcpClient.listResources());
//                logger.info("ПРОМПТЫ: {}", mcpClient.listPrompts());
//
//                CallToolRequest toolRequest;
//                CallToolResult toolResponse;
//
//                // Вызываем tool на получение погоды=)
//                toolRequest = CallToolRequest.builder()
//                        .name("getTemperature")
//                        .arguments(Map.of("latitude", "47.6062", "longitude", "-122.3321", "city", "Seattle"))
//                        .build();
//                toolResponse = mcpClient.callTool(toolRequest);
//                logger.info("Ответ на вызов tool getTemperature: {}", toolResponse);
//
//
//                // Вызываем тестовый tool, чтобы протестировать работу mcp sampling и elicitation
//                toolRequest = CallToolRequest.builder()
//                        .name("test_tool_2")
//                        .arguments(Map.of("input", "тест"))
//                        .progressToken(666124312) // Уникальный токен для идентификации конкретного процесса, по которому будет вестись учет прогресса
//                        .build();
//                toolResponse = mcpClient.callTool(toolRequest);
//                logger.info("Ответ от test_tool_2: {}", toolResponse);
//
//                // Запрос на nameCompletion с передачей promptReference
//                CompleteResult nameCompletion = mcpClient.completeCompletion(
//                        new CompleteRequest(
//                                new PromptReference("personalized-message"),
//                                new CompleteArgument("name", "J")));
//
//                logger.info("Name completions: {}", nameCompletion.completion());
//
//                String nameValue = nameCompletion.completion().values().get(3);
//
//                try {
//                    GetPromptResult promptResponse = mcpClient
//                            .getPrompt(new GetPromptRequest("personalized-message", Map.of("name", nameValue)));
//
//                    logger.info("Ответ на запрос на получение промпта: {}", promptResponse);
//                } catch (Exception e) {
//                    logger.error("Ошибка при попытке получить промпт: {}", e.getMessage());
//                }
//
//                // Запрос на nameCompletion с передачей resourceReference
//                nameCompletion = mcpClient.completeCompletion(
//                        new CompleteRequest(
//                                new ResourceReference("user-status://{username}"),
//                                new CompleteArgument("username", "J")));
//
//                logger.info("Name completions: {}", nameCompletion.completion());
//
//                // Получив completion имени юзера - указываем его в запросе на чтение ресурса
//                McpSchema.ReadResourceResult resourceResponse = mcpClient.readResource(new ReadResourceRequest("user-status://" + nameCompletion.completion().values().get(0)));
//
//                logger.info("Ответ на запрос на чтение ресурса: {}", resourceResponse);
//
//            }
//        };
//    }
//}
