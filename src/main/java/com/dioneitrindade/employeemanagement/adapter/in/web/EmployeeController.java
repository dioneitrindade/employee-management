package com.dioneitrindade.employeemanagement.adapter.in.web;

import com.dioneitrindade.employeemanagement.adapter.in.web.dto.CreateEmployeeRequest;
import com.dioneitrindade.employeemanagement.application.port.in.CreateEmployeeCommand;
import com.dioneitrindade.employeemanagement.application.port.in.EmployeeUseCase;
import com.dioneitrindade.employeemanagement.domain.model.Employee;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeUseCase useCase;

    public EmployeeController(EmployeeUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    public List<Employee> findAll() {
        return useCase.findAll();
    }

    @PostMapping
    public ResponseEntity<Employee> create(@Valid @RequestBody CreateEmployeeRequest request) {
        var employee = useCase.create(new CreateEmployeeCommand(request.name(), request.email(),
                request.departmentId(), request.positionId(), request.status()));
        return ResponseEntity.created(URI.create("/employees/" + employee.id())).body(employee);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        useCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public List<Employee> search(@RequestParam("department") String department) {
        return useCase.searchByDepartment(department);
    }
}
