package com.springai.tool;

import com.springai.entity.Employee;
import com.springai.guardrail.ToolInvocationGuardrail;
import com.springai.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class EmployeeTools {
    private static final Logger logger = LoggerFactory.getLogger(EmployeeTools.class);

    private final EmployeeService service;
    private final ToolInvocationGuardrail guardrail;

    public EmployeeTools(EmployeeService service, ToolInvocationGuardrail guardrail) {
        this.service = service;
        this.guardrail = guardrail;
    }

    @Tool(description = """
            Search employees based on optional filters.
            You can filter by name, email, employeeBand, location, or role.
            Any parameter can be null if not needed.
            """)
    public List<Employee> searchEmployees(String name, String email, String employeeBand,
                                          String location, String role) {
        long startTime = System.currentTimeMillis();
        try {
            guardrail.validateBeforeToolInvocation("searchEmployees", "search employees",
                    name, email, employeeBand, location, role);
            logger.info("Executing searchEmployees with filters - name: {}, email: {}, band: {}, location: {}, role: {}",
                    name, email, employeeBand, location, role);
            List<Employee> results = service.search(name, email, employeeBand, location, role);
            long duration = System.currentTimeMillis() - startTime;
            logger.info("searchEmployees completed successfully in {}ms, returned {} results", duration, results.size());
            return results;
        } catch (Exception ex) {
            logger.error("searchEmployees failed after {}ms: {}", System.currentTimeMillis() - startTime, ex.getMessage());
            throw ex;
        }
    }
}
