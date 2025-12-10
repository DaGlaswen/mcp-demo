package org.springframework.ai.mcp.samples.client;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springaicommunity.mcp.annotation.McpElicitation;
import org.springaicommunity.mcp.annotation.McpLogging;
import org.springaicommunity.mcp.annotation.McpProgress;
import org.springaicommunity.mcp.annotation.McpSampling;
import org.springaicommunity.mcp.context.StructuredElicitResult;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.CreateMessageRequest;
import io.modelcontextprotocol.spec.McpSchema.CreateMessageResult;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import io.modelcontextprotocol.spec.McpSchema.LoggingMessageNotification;
import io.modelcontextprotocol.spec.McpSchema.ProgressNotification;

@Service
public class McpClientHandlerProviders {

	private static final Logger logger = LoggerFactory.getLogger(McpClientHandlerProviders.class);

    private final ChatClient chatClient;

    public McpClientHandlerProviders(@Qualifier("chatClientWithMemory") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
	 * Обрабатывает уведомления о прогрессе для клиента, идентифицированного по {@code clientId = "server1"}.
	 * <br>
	 * {@code clientId} настраивается через свойства приложения, например:
	 * <ul>
	 *   <li>{@code spring.ai.mcp.client.sse.connections.server1.url=...}</li>
	 *   <li>{@code spring.ai.mcp.client.streamable-http.connections.server1.url=...}</li>
	 * </ul>
	 *
	 * Обработчик назначен только клиенту с ID "server1".
	 *
	 * @param progressNotification уведомление о прогрессе, полученное от сервера
	 */
	@McpProgress(clients = "server1")
	public void progressHandler(ProgressNotification progressNotification) {
		logger.info("MCP PROGRESS: [{}] progress: {} total: {} message: {}",
				progressNotification.progressToken(), progressNotification.progress(),
				progressNotification.total(), progressNotification.message());
	}

	@McpLogging(clients = "server1")
	public void loggingHandler(LoggingMessageNotification loggingMessage) {
		logger.info("MCP LOGGING: [{}] {}", loggingMessage.level(), loggingMessage.data());
	}

	@McpSampling(clients = "server1")
	public CreateMessageResult samplingHandler(CreateMessageRequest llmRequest) {
		logger.info("MCP SAMPLING: {}", llmRequest);

		String userPrompt = ((McpSchema.TextContent) llmRequest.messages().get(0).content()).text();
		String modelHint = llmRequest.modelPreferences().hints().get(0).name();

        String content = chatClient.prompt(userPrompt).call().content();

        return CreateMessageResult.builder()
				.content(new McpSchema.TextContent(content))
				.build();
	}

	public record Person(String name, Number age) {}

	@McpElicitation(clients = "server1")
	public StructuredElicitResult<Person> elicitationHandler(McpSchema.ElicitRequest request) {
		logger.info("MCP ELICITATION: {}", request);
		return new StructuredElicitResult<>(ElicitResult.Action.ACCEPT, new Person("John Doe", 42), null);
	}

}
