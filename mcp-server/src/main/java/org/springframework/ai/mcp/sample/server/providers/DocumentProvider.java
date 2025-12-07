/* 
* Copyright 2025 - 2025 the original author or authors.
* 
* Licensed under the Apache License, Version 2.0 (the "License");
* you may not use this file except in compliance with the License.
* You may obtain a copy of the License at
* 
* https://www.apache.org/licenses/LICENSE-2.0
* 
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.
*/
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
import org.springaicommunity.mcp.annotation.McpArg;
import org.springaicommunity.mcp.annotation.McpPrompt;
import org.springaicommunity.mcp.annotation.McpResource;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;

import org.springframework.stereotype.Service;


@Service
public class DocumentProvider {

	private static final String DOCS_DIR = Paths.get(
        System.getProperty("user.dir"), "docs"
    ).toString();

	public static String getDocPath(String docId) {
		return Paths.get(DOCS_DIR, docId).toString();    
	}

	@McpTool(description = "Читает содержимое документа и возвращает его в виде строки.", name = "read_doc_contents")
	public String readDocContents(@McpToolParam String docId) {
        Path docPath = Paths.get(getDocPath(docId));
        if (!Files.exists(docPath)) {
            throw new IllegalArgumentException("Doc with id " + docId + " not found");
        }

		try {
        	return Files.readString(docPath);
		} catch (Exception ex) {
			throw new RuntimeException("Failed to read the document " + docId, ex);
		}
	}	
	
	@McpTool(description = "Редактирует документ, заменяя строку в содержимом документа новой строкой", name = "edit_document")
	public void editDocument(@McpToolParam String docId, 
		@McpToolParam String oldContent, 
		@McpToolParam String newContent) {

        Path docPath = Paths.get(getDocPath(docId));
        if (!Files.exists(docPath)) {
            throw new IllegalArgumentException("Doc with id " + docId + " not found");
        }

		try {
        String content = Files.readString(docPath);
        content = content.replace(oldContent, newContent);
        Files.writeString(docPath, content);

		} catch (Exception ex) {
			throw new RuntimeException("Не удалось внести правку в документ " + docId, ex);
		}
	}	
	
	@McpResource(uri = "docs://documents", mimeType = "application/json")
	public List<String> listDocs() {

		try (Stream<Path> stream = Files.list(Paths.get(DOCS_DIR))) {
            return stream
                .map(Path::getFileName)
                .map(Path::toString)
                .collect(Collectors.toList());
        } catch( Exception ex) {
			throw new RuntimeException("Не удалось составить список документов", ex);
		}
	}

	@McpResource(uri = "docs://documents/{docId}", mimeType = "text/plain")
	public String fetchDoc(String docId) {
        Path docPath = Paths.get(getDocPath(docId));
        if (!Files.exists(docPath)) {
            throw new IllegalArgumentException("Документ с id " + docId + " не был найден");
        }
        try {
			return Files.readString(docPath);
		} catch (IOException e) {
			throw new RuntimeException("Не удалось прочитать документ " + docId, e);
		}
	}

	@McpPrompt(name = "format", description = "Переписывает содержимое документа в формате Markdown.")
	public PromptMessage format(@McpArg(name = "docId", required = true) String docId) {

	    var prompt = """
			Твоя цель - переформатировать документ, чтобы он был написан с использованием синтаксиса markdown.

			Id документа, который нужно переформатировать:
			<document_id>
			%s
			</document_id>

			Добавь заголовки, маркированные списки, таблицы и т.д. по необходимости. Не стесняйся добавлять дополнительный текст, но не изменяй смысл отчета.
			Используй инструмент 'edit_document' для редактирования документа. После редактирования документа ответь финальной версией документа. Не объясняй свои изменения.
			""".formatted(docId);			

		return new PromptMessage(Role.USER, new TextContent(prompt));

	}




}
