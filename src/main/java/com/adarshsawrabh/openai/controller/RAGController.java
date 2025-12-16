package com.adarshsawrabh.openai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/api/ai/rag")
public class RAGController {

    private final ChatClient openAIChatClient;
    private final VectorStore vectorStore;
    private final ChatClient webSearchChatClient;

    @Value("classpath:/promptTemplates/systemPromptDocDataTemplate.st")
    Resource systemPromptDocDataTemplate;

    @Value("classpath:/promptTemplates/easyBytesSystemPromptTemplate.st")
    Resource eazyBytesSystemPromptTemplate;

    public RAGController(@Qualifier("chatMemoryChatClient") ChatClient openAIChatClient, @Qualifier("webSearchRAGChatClient") ChatClient webSearchChatClient, VectorStore vectorStore) {
        this.openAIChatClient = openAIChatClient;
        this.vectorStore = vectorStore;
        this.webSearchChatClient = webSearchChatClient;
    }

    @GetMapping("/sentences/chat")
    public ResponseEntity<String> chatWithDocData(@RequestHeader("username") String username, @RequestParam("msg") String msg) {
        // Build a search request to find the top 5 semantically similar documents from the vector store that match the user's query with at least 50% similarity
        SearchRequest searchRequest = SearchRequest.builder()
                .query(msg)
                .topK(5)
                .similarityThreshold(0.5)
                .build();

        // Execute similarity search to retrieve semantically similar documents from the vector store
        List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);

        // Extract text from all similar documents and join them with line separators to create context for the AI model
        String similarContext = similarDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));

        return new ResponseEntity<>(openAIChatClient.prompt()
                .system(promptSystemSpec -> promptSystemSpec.text(systemPromptDocDataTemplate)
                        .param("documents", similarContext))
                .advisors(a -> a.param(CONVERSATION_ID, username))
                .user(msg)
                .call()
                .content(), HttpStatus.OK);
    }

    @GetMapping("/pdf/chat")
    public ResponseEntity<String> chatWithDocumentData(@RequestHeader("username") String username, @RequestParam("msg") String msg) {

        /*
        SearchRequest searchRequest = SearchRequest.builder()
                .query(msg)
                .topK(5)
                .similarityThreshold(0.5)
                .build();

        List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);

        String similarContext = similarDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));

        return new ResponseEntity<>(openAIChatClient.prompt()
                .system(promptSystemSpec -> promptSystemSpec.text(eazyBytesSystemPromptTemplate)
                        .param("documents", similarContext))
                .advisors(a -> a.param(CONVERSATION_ID, username))
                .user(msg)
                .call()
                .content(), HttpStatus.OK);
         */

        // Above code commented as we are using RetrievalAugmentationAdvisor for retrieval and context provision configured in ChatClientConfig file

        return new ResponseEntity<>(openAIChatClient.prompt()
                .advisors(a -> a.param(CONVERSATION_ID, username))
                .user(msg)
                .call()
                .content(), HttpStatus.OK);
    }

    @GetMapping("/web-search/chat")
    public ResponseEntity<String> webSearchChat(@RequestHeader("username") String username, @RequestParam("message") String message) {
        String answer = webSearchChatClient.prompt()
                .advisors(a -> a.param(CONVERSATION_ID, username))
                .user(message)
                .call()
                .content();
        return ResponseEntity.ok(answer);
    }
}
