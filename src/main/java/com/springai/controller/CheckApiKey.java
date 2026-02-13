package com.springai.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class CheckApiKey {

    @Value("${spring.ai.google.genai.api-key}")
    private String apiKey;

    @GetMapping("/check-key")
    public String checkKey() {
        return apiKey != null && !apiKey.isEmpty()
                ? "API Key Loaded Successfully"
                : "API Key NOT Loaded";
    }
}
