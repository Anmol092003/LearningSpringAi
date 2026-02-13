package com.springai.service;

import com.springai.entity.Employee;
import com.springai.repository.EmployeeRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {
    private EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public Employee create(Employee employee) {
        return repository.save(employee);
    }

    public List<Employee> getAll() {
        return repository.findAll();
    }

    public Employee getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public Employee update(Long id, Employee updated) {
        Employee emp = getById(id);
        emp.setName(updated.getName());
        emp.setEmail(updated.getEmail());
        emp.setEmployeeBand(updated.getEmployeeBand());
        emp.setLocation(updated.getLocation());
        emp.setRole(updated.getRole());
        return repository.save(emp);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<Employee> search(String name,
                                 String email,
                                 String employeeBand,
                                 String location,
                                 String role) {

        Specification<Employee> spec =
                (root, query, cb) -> cb.conjunction(); // start with TRUE condition

        if (name != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("name"), name));
        }

        if (email != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("email"), email));
        }

        if (employeeBand != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("employeeBand"), employeeBand));
        }

        if (location != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("location"), location));
        }

        if (role != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("role"), role));
        }

        return repository.findAll(spec);
    }

}
