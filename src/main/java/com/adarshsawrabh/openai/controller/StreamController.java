package com.adarshsawrabh.openai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class StreamController {

    private final ChatClient openAIChatClient;

    public StreamController(@Qualifier("openAIChatClient")ChatClient openAIChatClient) {
        this.openAIChatClient = openAIChatClient;
    }

    @GetMapping("/openai/stream/chat")
    public Flux<String> openAIStreamChat(@RequestParam("msg") String msg){
        return openAIChatClient.prompt().user(msg).stream().content();
    }
}
