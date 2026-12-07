package com.dioneitrindade.employeemanagement.adapter.in.web;

import com.dioneitrindade.employeemanagement.adapter.in.web.dto.CreateDepartmentRequest;
import com.dioneitrindade.employeemanagement.application.port.in.CreateDepartmentCommand;
import com.dioneitrindade.employeemanagement.application.port.in.DepartmentUseCase;
import com.dioneitrindade.employeemanagement.domain.model.Department;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentUseCase useCase;

    public DepartmentController(DepartmentUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<Department> create(@Valid @RequestBody CreateDepartmentRequest request) {
        var department = useCase.create(new CreateDepartmentCommand(request.name(), request.costCenterCode()));
        return ResponseEntity.created(URI.create("/departments/" + department.id())).body(department);
    }
}
