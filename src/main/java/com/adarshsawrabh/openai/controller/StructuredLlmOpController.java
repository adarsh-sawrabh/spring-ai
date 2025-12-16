package com.adarshsawrabh.openai.controller;

import com.adarshsawrabh.openai.model.CountryCities;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ai/structuredLlm")
public class StructuredLlmOpController {

    private final ChatClient openAIChatClient;

    public StructuredLlmOpController(@Qualifier("openAIChatClient")ChatClient openAIChatClient) {
        this.openAIChatClient = openAIChatClient;
    }

    @GetMapping("/openai/structured-response/chat-bean")
    public ResponseEntity<CountryCities> openAIChatBean(@RequestParam("msg") String msg){
        return new ResponseEntity<>(openAIChatClient.prompt().advisors(new SimpleLoggerAdvisor()).user(msg).call().entity(new BeanOutputConverter<>(CountryCities.class)), HttpStatus.OK);
    }

    @GetMapping("/openai/structured-response/chat-list")
    public ResponseEntity<List<String>> openAIChatList(@RequestParam("msg") String msg){
        return new ResponseEntity<>(openAIChatClient.prompt().advisors(new SimpleLoggerAdvisor()).user(msg).call().entity(new ListOutputConverter()), HttpStatus.OK);
    }

    @GetMapping("/openai/structured-response/chat-map")
    public ResponseEntity<Map<String, Object>> openAIChatMap(@RequestParam("msg") String msg){
        return new ResponseEntity<>(openAIChatClient.prompt().advisors(new SimpleLoggerAdvisor()).user(msg).call().entity(new MapOutputConverter()), HttpStatus.OK);
    }

    @GetMapping("/openai/structured-response/chat-beanList")
    public ResponseEntity<List<CountryCities>> openAIChatBeanList(@RequestParam("msg") String msg){
        return new ResponseEntity<>(openAIChatClient.prompt().advisors(new SimpleLoggerAdvisor()).user(msg).call().entity(new ParameterizedTypeReference<List<CountryCities>>() {
        }), HttpStatus.OK);
    }
}
