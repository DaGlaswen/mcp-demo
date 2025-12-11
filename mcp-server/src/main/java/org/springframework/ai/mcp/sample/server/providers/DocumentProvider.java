package org.springframework.ai.mcp.sample.server.providers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import io.modelcontextprotocol.spec.McpSchema.PromptMessage;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springaicommunity.mcp.annotation.McpArg;
import org.springaicommunity.mcp.annotation.McpPrompt;
import org.springaicommunity.mcp.annotation.McpResource;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;

import org.springaicommunity.mcp.context.McpSyncRequestContext;
import org.springframework.stereotype.Service;


@Service
public class DocumentProvider {

    private static final Logger logger = LoggerFactory.getLogger(DocumentProvider.class);

    private static final String DOCS_DIR = "/Users/glaswen/Documents/Yuri-Demo/mcp-demo/docs";

	public static String getDocPath(String docId) {
		return Paths.get(DOCS_DIR, docId).toString();    
	}

	@McpTool(description = "Читает содержимое документа и возвращает его в виде строки.", name = "read_doc_contents")
	public String readDocContents(McpSyncRequestContext ctx, @McpToolParam String docId) {

        ctx.info(String.format("Был принят запрос на чтение содержимого документа %s", docId));
        Path docPath = Paths.get(getDocPath(docId));
        ctx.info(String.format("Текущий doc path: %s", docPath));

        try {
            if (!Files.exists(docPath)) {
                throw new IllegalArgumentException("Документ " + docId + " не был найден");
            }
            return Files.readString(docPath);
        } catch (IOException e) {
            String errorMessage = "I/O Ошибка при операции чтения документа " + docId;
            ctx.error(errorMessage);
            throw new RuntimeException(errorMessage, e);
        } catch (Exception e) {
            ctx.error(e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

	@McpTool(description = "Редактирует документ, заменяя строку в содержимом документа новой строкой", name = "edit_document")
	public void editDocument(McpSyncRequestContext ctx, @McpToolParam String docId, 
		@McpToolParam String oldContent, 
		@McpToolParam String newContent) {

        ctx.info(String.format("Был принят запрос на редактирование документа %s", docId));
        Path docPath = Paths.get(getDocPath(docId));

        try {
            if (!Files.exists(docPath)) {
                throw new IllegalArgumentException("Документ " + docId + " не был найден");
            }
            String content = Files.readString(docPath);
            content = content.replace(oldContent, newContent);
            Files.writeString(docPath, content);
            ctx.info(String.format("Документ %s успешно отредактирован", docId));
        } catch (IOException e) {
            String errorMessage = "I/O Ошибка при редактировании документа " + docId;
            ctx.error(errorMessage);
            throw new RuntimeException(errorMessage, e);
        } catch (Exception e) {
            ctx.error(e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
	}	
	
	@McpResource(uri = "docs://documents", mimeType = "application/json")
	public List<String> listDocs(McpSyncRequestContext ctx) {

        ctx.info("Был принят запрос на получение списка документов");
        try (Stream<Path> stream = Files.list(Paths.get(DOCS_DIR))) {
            List<String> docs = stream
                .map(Path::getFileName)
                .map(Path::toString)
                .collect(Collectors.toList());
            ctx.info(String.format("Список документов получен успешно, всего документов: %d", docs.size()));
            return docs;
        } catch(IOException e) {
            String errorMessage = "I/O Ошибка при получении списка документов";
            ctx.error(errorMessage);
            throw new RuntimeException(errorMessage, e);
        } catch( Exception e) {
            ctx.error(e.getMessage());
			throw new RuntimeException(e.getMessage());
		}
	}

	@McpResource(uri = "docs://documents/{docId}", mimeType = "text/plain")
	public String fetchDoc(McpSyncRequestContext ctx, String docId) {
        ctx.info(String.format("Был принят запрос на чтение документа %s", docId));
        Path docPath = Paths.get(getDocPath(docId));

        try {
            if (!Files.exists(docPath)) {
                throw new IllegalArgumentException("Документ с id " + docId + " не был найден");
            }
            String content = Files.readString(docPath);
            ctx.info(String.format("Документ %s успешно прочитан", docId));
            return content;
        } catch (IOException e) {
            String errorMessage = "I/O Ошибка при чтении документа " + docId;
            ctx.error(errorMessage);
            throw new RuntimeException(errorMessage, e);
        } catch (Exception e) {
            ctx.error(e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
	}

	@McpPrompt(name = "format", description = "Переписывает содержимое документа в формате Markdown.")
	public PromptMessage format(McpSyncRequestContext ctx, @McpArg(name = "docId", required = true) String docId) {

        ctx.info(String.format("Был принят запрос на форматирование документа %s", docId));
        try {
	        var prompt = """
			Твоя цель - переформатировать документ, чтобы он был написан с использованием синтаксиса markdown.

			Id документа, который нужно переформатировать:
			<document_id>
			%s
			</document_id>

			Добавь заголовки, маркированные списки, таблицы и т.д. по необходимости. Не стесняйся добавлять дополнительный текст, но не изменяй смысл отчета.
			Используй инструмент 'edit_document' для редактирования документа. После редактирования документа ответь финальной версией документа. Не объясняй свои изменения.
			""".formatted(docId);			

			ctx.info(String.format("Документ %s успешно отформатирован", docId));
			return new PromptMessage(Role.USER, new TextContent(prompt));
        } catch (Exception e) {
            ctx.error(e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
	}




}
