package com.adarshsawrabh.openai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/api")
public class ChatMemoryController {

    private final ChatClient openAIChatClient;

    public ChatMemoryController(@Qualifier("chatMemoryChatClient") ChatClient openAIChatClient) {
        this.openAIChatClient = openAIChatClient;
    }

    @GetMapping("/openai/chat-memory")
    public ResponseEntity<String> openAIChatMemoryBean(@RequestParam("msg") String msg) {
        return new ResponseEntity<>(openAIChatClient.prompt()
                .user(msg)
                .call()
                .content(), HttpStatus.OK);
    }
    @GetMapping("/openai/chat-memory/uniqueConversationId")
    public ResponseEntity<String> openAIChatMemoryWithUniqueConversationId(@RequestHeader("username") String username, @RequestParam("msg") String msg) {
        return new ResponseEntity<>(openAIChatClient.prompt()
                .user(msg)
                .advisors(advisorSpec -> advisorSpec.param(CONVERSATION_ID, username))
                .call()
                .content(), HttpStatus.OK);
    }
}
