package com.project.DocumentAnalyzer.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DocumentQueryService {
    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @Value("classpath:/prompts/rag-prompt.st")
    private org.springframework.core.io.Resource ragPromptTemplate;

    public DocumentQueryService(ChatClient.Builder chatClientBuilder, VectorStore vectorStore){
        this.chatClient = chatClientBuilder.build();
        this.vectorStore = vectorStore;
    }

    public String getAnswer(String query){// Step 1: Perform the vector similarity search to retrieve the relevant document

        List<Document> documents = vectorStore.similaritySearch(query);
        // chunks.
        String context = documents.stream()
                .map(doc -> {
                    String source = (String) doc.getMetadata().get("source");
                    return "Source: " + source + "\nContent: " + doc.getFormattedContent();
                }).collect(Collectors.joining(System.lineSeparator()+ "---" + System.lineSeparator()));

        // Step 2: Create a prompt for the LLM using the retrieved context.
        PromptTemplate promptTemplate = new PromptTemplate(ragPromptTemplate);
        Prompt prompt = promptTemplate.create(Map.of(
                "context", context,
                "query", query
        ));

        // Step 3: Call the Ollama model to generate a response.
        return chatClient.prompt(prompt).call().content();
    }
}
