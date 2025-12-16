package com.adarshsawrabh.openai.controller;


import com.adarshsawrabh.openai.advisor.TokenUsageAuditAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatClient openAIChatClient;
    private final ChatClient ollamaAIChatClient;
    private final ChatClient defaultChatClient;
    private final ChatOptions chatOptions;

    @Value("classpath:/promptTemplates/userPromptTemplate.st")
    Resource userPromptTemplate;

    @Value("classpath:/promptTemplates/systemPromptTemplate.st")
    Resource systemPromptTemplate;

    public ChatController(@Qualifier("openAIChatClient") ChatClient openAIChatClient,
                          @Qualifier("ollamaAIChatClient") ChatClient ollamaAIChatClient, OpenAiChatModel openAiChatModel){
        this.openAIChatClient = openAIChatClient;
        this.ollamaAIChatClient = ollamaAIChatClient;
        this.defaultChatClient = ChatClient.builder(openAiChatModel).defaultAdvisors(new SimpleLoggerAdvisor()) //default advisor for logging
                                        .defaultSystem("""
                                         You are an internal HR assistant. Your role is to help \n" +
                "                        employees with questions & issues related to HR policies such as leaves policy, \n" +
                "                        working hours, benefits and code of conduct.\n" +
                "                        If a user requests help with anything outside of these \n" +
                "                        topics, respond politely and inform them that you are \n" +
                "                        only able to assist with queries related to HR policies.""").build();
        chatOptions = ChatOptions.builder()
                .temperature(0.7)
                .topP(0.9)
                .build();
    }

    @GetMapping("/openai/chat")
    public String openAIChat(@RequestParam("msg") String msg){
        return openAIChatClient.prompt(msg).call().content();
    }

    @GetMapping("/ollama/chat")
    public String ollamaAIChat(@RequestParam("msg") String msg){
        return ollamaAIChatClient.prompt(msg).call().content();
    }

    @GetMapping("/openai/role-option1/chat")
    public String openAIRoleBased1Chat(@RequestParam("msg") String msg){
        return openAIChatClient.prompt().system("""
                                         You are an internal IT helpdesk assistant. Your role is to assist \n" +
                "                        employees with IT-related issues such as resetting passwords, \n" +
                "                        unlocking accounts, and answering questions related to IT policies.\n" +
                "                        If a user requests help with anything outside of these \n" +
                "                        responsibilities, respond politely and inform them that you are \n" +
                "                        only able to assist with IT support tasks within your defined scope.""")
                .user(msg).call().content();
    }

    // OR

    @GetMapping("/openai/role-option2/chat")
    public String openAIRoleBased2Chat(@RequestParam("msg") String msg){
        return defaultChatClient.prompt().user(msg).call().content();
    }

    @GetMapping("/openai/promptTemplate/email")
    public String openAIPromptTemplateEmailResponse(@RequestParam("customerName") String customerName,
                                           @RequestParam("customerMessage") String customerMessage){
        return openAIChatClient
                .prompt()
                .system("""
                        You are a professional customer support assistant. \n" +
                        Your task is to draft polite and professional email responses to customer inquiries to improve \n" +
                        the productivity of the customer support team.
                        """)
                .user(promptUserSpec -> promptUserSpec.text(userPromptTemplate)
                        .param("customerName", customerName)
                        .param("customerMessage", customerMessage))
                .call().content();
    }

    @GetMapping("/openai/promptTemplate/prompt-stuffing")
    public String openAIPromptStuffing(@RequestParam("message") String message){
        return openAIChatClient
                .prompt()
                .system(systemPromptTemplate)
                .user(message)
                .call().content();
    }

    @GetMapping("/openai/advisors/chat")
    public String openAIcustomAdvisorChat(@RequestParam("msg") String msg){
        return defaultChatClient.prompt().advisors(new TokenUsageAuditAdvisor()).user(msg).call().content();
    }

    @GetMapping("/openai/chat-options")
    public String openAIChatOptions(@RequestParam("msg") String msg){
        return openAIChatClient.prompt()
                                .advisors(new TokenUsageAuditAdvisor())
                                .options(chatOptions)
                                .system("""
                                You are a professional customer support assistant. \n" +
                                Your task is to draft polite and professional email responses to customer inquiries to improve \n" +
                                the productivity of the customer support team.
                                """)
                                .user(msg)
                                .call()
                                .content();
    }
}
