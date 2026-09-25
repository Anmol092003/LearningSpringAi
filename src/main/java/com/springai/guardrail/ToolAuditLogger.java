package com.springai.guardrail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

/** Audit logger for tool invocations and guardrail events. */
@Component
public class ToolAuditLogger {
    private static final Logger auditLogger = LoggerFactory.getLogger("AUDIT");

    public void logToolInvocation(String clientId, String toolName, String parameters) {
        auditLogger.info("TOOL_INVOKED | client={} | tool={} | timestamp={} | params={}",
                clientId, toolName, OffsetDateTime.now(), parameters);
    }

    public void logGuardrailViolation(String clientId, String violationType, String reason) {
        auditLogger.warn("GUARDRAIL_VIOLATION | client={} | type={} | reason={} | timestamp={}",
                clientId, violationType, reason, OffsetDateTime.now());
    }

    public void logAuthorizationCheck(String clientId, String toolName, boolean authorized) {
        auditLogger.info("AUTH_CHECK | client={} | tool={} | authorized={} | timestamp={}",
                clientId, toolName, authorized, OffsetDateTime.now());
    }

    public void logToolExecutionResult(String clientId, String toolName, String status, long executionTimeMs) {
        auditLogger.info("TOOL_RESULT | client={} | tool={} | status={} | duration_ms={} | timestamp={}",
                clientId, toolName, status, executionTimeMs, OffsetDateTime.now());
    }
}
