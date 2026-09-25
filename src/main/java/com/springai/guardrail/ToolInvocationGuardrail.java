package com.springai.guardrail;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Central guardrail component that runs checks before a tool invocation. */
@Component
public class ToolInvocationGuardrail {
    private static final Logger logger = LoggerFactory.getLogger(ToolInvocationGuardrail.class);

    private final InputValidator inputValidator;
    private final RateLimiter rateLimiter;
    private final ToolAuthorizationChecker authChecker;
    private final ToolAuditLogger auditLogger;

    public ToolInvocationGuardrail(InputValidator inputValidator, RateLimiter rateLimiter,
                                   ToolAuthorizationChecker authChecker, ToolAuditLogger auditLogger) {
        this.inputValidator = inputValidator;
        this.rateLimiter = rateLimiter;
        this.authChecker = authChecker;
        this.auditLogger = auditLogger;
    }

    public void validateBeforeToolInvocation(String toolName, String userMessage, String... parameters) {
        String clientId = getClientIdentifier();
        long startTime = System.currentTimeMillis();
        try {
            logger.debug("Starting guardrail validation for tool: {}", toolName);
            inputValidator.validateUserInput(userMessage);
            if (parameters != null) {
                for (int i = 0; i < parameters.length; i++) {
                    inputValidator.validateToolParameter("param" + (i + 1), parameters[i]);
                }
            }
            rateLimiter.checkRateLimit(clientId);
            authChecker.checkToolAuthorization(toolName);
            auditLogger.logAuthorizationCheck(clientId, toolName, true);
            auditLogger.logToolInvocation(clientId, toolName,
                    parameters == null ? "" : String.join(", ", parameters));
            logger.info("All guardrail checks passed for tool: {} ({}ms)", toolName,
                    System.currentTimeMillis() - startTime);
        } catch (ToolGuardrailException ex) {
            auditLogger.logGuardrailViolation(clientId, ex.getGuardrailType(), ex.getMessage());
            auditLogger.logAuthorizationCheck(clientId, toolName, false);
            logger.warn("Guardrail violation: {}", ex.getDetailedMessage());
            throw ex;
        }
    }

    private String getClientIdentifier() {
        var attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) return "UNKNOWN";
        HttpServletRequest request = servletAttributes.getRequest();
        String forwardedFor = request.getHeader("X-Forwarded-For");
        return forwardedFor == null || forwardedFor.isBlank() ? request.getRemoteAddr() : forwardedFor.split(",")[0].trim();
    }
}
