package com.springai.guardrail;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Checks authorization before tool invocation. */
@Component
public class ToolAuthorizationChecker {
    private static final Logger logger = LoggerFactory.getLogger(ToolAuthorizationChecker.class);
    private final Map<String, Set<String>> toolPermissions = new ConcurrentHashMap<>();

    public ToolAuthorizationChecker() {
        toolPermissions.put("searchEmployees", Set.of("USER", "ADMIN"));
        toolPermissions.put("deleteEmployees", Set.of("ADMIN"));
    }

    public void checkToolAuthorization(String toolName) {
        String clientId = getClientIdentifier();
        String userRole = getUserRole();
        Set<String> allowedRoles = toolPermissions.getOrDefault(toolName, Collections.emptySet());

        // Unregistered tools are not restricted by this registry; actual tool-specific
        // authorization can be added with registerToolPermission.
        if (!allowedRoles.isEmpty() && !allowedRoles.contains(userRole)) {
            logger.warn("Unauthorized tool access attempt - client: {}, tool: {}, role: {}",
                    clientId, toolName, userRole);
            throw new ToolGuardrailException("AUTHORIZATION",
                    String.format("You are not authorized to use the '%s' tool. Required role: %s",
                            toolName, allowedRoles));
        }
        logger.debug("Authorization check passed for client: {}, tool: {}", clientId, toolName);
    }

    private String getClientIdentifier() {
        HttpServletRequest request = currentRequest();
        if (request == null) return "UNKNOWN";
        String forwardedFor = request.getHeader("X-Forwarded-For");
        return forwardedFor == null || forwardedFor.isBlank() ? request.getRemoteAddr() : forwardedFor.split(",")[0].trim();
    }

    private String getUserRole() {
        HttpServletRequest request = currentRequest();
        if (request == null) return "USER";
        String role = request.getHeader("X-User-Role");
        return role == null || role.isBlank() ? "USER" : role.trim().toUpperCase(java.util.Locale.ROOT);
    }

    private HttpServletRequest currentRequest() {
        var attributes = RequestContextHolder.getRequestAttributes();
        return attributes instanceof ServletRequestAttributes servletAttributes
                ? servletAttributes.getRequest() : null;
    }

    public void registerToolPermission(String toolName, Set<String> allowedRoles) {
        toolPermissions.put(toolName, Set.copyOf(allowedRoles));
        logger.info("Registered tool permission - tool: {}, roles: {}", toolName, allowedRoles);
    }
}
