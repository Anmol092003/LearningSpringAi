package com.springai.guardrail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Validates and sanitizes user input before tool invocation.
 */
@Component
public class InputValidator {
    private static final Logger logger = LoggerFactory.getLogger(InputValidator.class);

    @Value("${guardrail.input.max-length:5000}")
    private int maxInputLength;

    @Value("${guardrail.input.max-parameter-length:500}")
    private int maxParameterLength;

    private static final String[] BLOCKED_KEYWORDS = {
            "DROP", "DELETE", "TRUNCATE", "INSERT", "UPDATE",
            "EXEC", "EXECUTE", "SCRIPT", "--", "/*", "*/"
    };

    public void validateUserInput(String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new ToolGuardrailException("INPUT_VALIDATION", "Message cannot be empty");
        }
        if (message.length() > maxInputLength) {
            throw new ToolGuardrailException("INPUT_VALIDATION",
                    String.format("Message exceeds maximum length of %d characters", maxInputLength));
        }
        checkForSuspiciousPatterns(message, "message");
        logger.debug("User input validation passed for message of length: {}", message.length());
    }

    public void validateToolParameter(String paramName, String paramValue) {
        if (paramValue == null) {
            return;
        }
        if (paramValue.length() > maxParameterLength) {
            throw new ToolGuardrailException("PARAMETER_VALIDATION",
                    String.format("Parameter '%s' exceeds maximum length of %d characters",
                            paramName, maxParameterLength));
        }
        checkForSuspiciousPatterns(paramValue, "parameter: " + paramName);
        logger.debug("Parameter validation passed for {}", paramName);
    }

    private void checkForSuspiciousPatterns(String input, String fieldName) {
        String normalizedInput = input.toUpperCase(java.util.Locale.ROOT);
        for (String keyword : BLOCKED_KEYWORDS) {
            if (normalizedInput.contains(keyword)) {
                logger.warn("Suspicious keyword detected in {}", fieldName);
                throw new ToolGuardrailException("INJECTION_DETECTION",
                        String.format("Potentially harmful content detected in %s", fieldName));
            }
        }
    }

    public String sanitize(String input) {
        return input == null ? null : input.trim();
    }
}
