package com.springai.guardrail;

/**
 * Exception thrown when guardrail validation fails.
 */
public class ToolGuardrailException extends RuntimeException {
    private final String guardrailType;

    public ToolGuardrailException(String guardrailType, String message) {
        super(message);
        this.guardrailType = guardrailType;
    }

    public String getGuardrailType() {
        return guardrailType;
    }

    public String getDetailedMessage() {
        return String.format("[%s] %s", guardrailType, getMessage());
    }
}
