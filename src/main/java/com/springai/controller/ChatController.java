package com.springai.controller;


import com.springai.tool.EmployeeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ChatController {

    private final ChatClient chatClient;

    private EmployeeTools employeeTools;

    public ChatController(ChatClient.Builder chatClientBuilder,EmployeeTools employeeTools){
        this.employeeTools = employeeTools;
        this.chatClient=chatClientBuilder.build();
    }

    @GetMapping("/ai")
    String generation(@RequestParam String userInput) {
        return this.chatClient.prompt()
                .user(userInput)
                .call()
                .content();
    }

    @Value("classpath:prompt/userprompt.st")
    private Resource promptResource;

    //GET http://localhost:8080/popular?genric=fitness
    @GetMapping("/popular")
    public String findPopularYoutuber(@RequestParam(value = "genric" , defaultValue = "tech") String genric){
        PromptTemplate pt = new PromptTemplate(promptResource);

        Prompt p = pt.create(Map.of("genric",genric));
        return chatClient
                .prompt(p)
                .call()
                .content();

    }

    @GetMapping("/tool")
    public String askAI(@RequestParam String message) {

       return chatClient.prompt()
                .user(message)
                .tools(employeeTools)
                .call()
                .content();
    }

}
