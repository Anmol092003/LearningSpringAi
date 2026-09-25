package com.springai.controller;

import com.springai.guardrail.ToolGuardrailException;
import com.springai.guardrail.ToolInvocationGuardrail;
import com.springai.tool.EmployeeTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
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
    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    private final ChatClient chatClient;
    private final EmployeeTools employeeTools;
    private final ToolInvocationGuardrail guardrail;

    public ChatController(ChatClient.Builder chatClientBuilder, EmployeeTools employeeTools,
                          ToolInvocationGuardrail guardrail) {
        this.employeeTools = employeeTools;
        this.guardrail = guardrail;
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/ai")
    String generation(@RequestParam String userInput) {
        try {
            logger.info("Received AI generation request");
            if (userInput == null || userInput.trim().isEmpty()) return "Error: Input cannot be empty";
            return chatClient.prompt().user(userInput).call().content();
        } catch (Exception ex) {
            logger.error("Error in AI generation: {}", ex.getMessage());
            return "Error: " + ex.getMessage();
        }
    }

    @Value("classpath:prompt/userprompt.st")
    private Resource promptResource;

    @GetMapping("/popular")
    public String findPopularYoutuber(@RequestParam(value = "genric", defaultValue = "tech") String genric) {
        try {
            logger.info("Received popular youtuber request for genre: {}", genric);
            PromptTemplate pt = new PromptTemplate(promptResource);
            Prompt p = pt.create(Map.of("genric", genric));
            return chatClient.prompt(p).call().content();
        } catch (Exception ex) {
            logger.error("Error in popular youtuber search: {}", ex.getMessage());
            return "Error: " + ex.getMessage();
        }
    }

    @GetMapping("/tool")
    public String askAI(@RequestParam String message) {
        long startTime = System.currentTimeMillis();
        try {
            logger.info("Received tool invocation request");
            guardrail.validateBeforeToolInvocation("askAI", message, message);
            String response = chatClient.prompt().user(message).tools(employeeTools).call().content();
            logger.info("Tool invocation completed successfully in {}ms", System.currentTimeMillis() - startTime);
            return response;
        } catch (ToolGuardrailException ex) {
            logger.warn("Guardrail violation in tool invocation after {}ms: {}",
                    System.currentTimeMillis() - startTime, ex.getDetailedMessage());
            return "Error: " + ex.getDetailedMessage();
        } catch (Exception ex) {
            logger.error("Unexpected error in tool invocation after {}ms: {}",
                    System.currentTimeMillis() - startTime, ex.getMessage());
            return "Error: Unable to process request. " + ex.getMessage();
        }
    }
}
