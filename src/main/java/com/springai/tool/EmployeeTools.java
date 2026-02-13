package com.springai.tool;

import com.springai.entity.Employee;
import com.springai.service.EmployeeService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class EmployeeTools {
    private EmployeeService service;

    public EmployeeTools(EmployeeService service) {
        this.service = service;
    }


    @Tool(description = """
            Search employees based on optional filters.
            You can filter by name, email, employeeBand, location, or role.
            Any parameter can be null if not needed.
            """)
    public List<Employee> searchEmployees(
            String name,
            String email,
            String employeeBand,
            String location,
            String role) {

        return service.search(name, email, employeeBand, location, role);
    }
}
