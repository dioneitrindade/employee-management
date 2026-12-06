package com.dioneitrindade.employeemanagement.application.service;

import com.dioneitrindade.employeemanagement.application.port.in.CreateDepartmentCommand;
import com.dioneitrindade.employeemanagement.application.port.in.DepartmentUseCase;
import com.dioneitrindade.employeemanagement.application.port.out.DepartmentPersistencePort;
import com.dioneitrindade.employeemanagement.domain.model.Department;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DepartmentApplicationService implements DepartmentUseCase {

    private static final Logger log = LoggerFactory.getLogger(DepartmentApplicationService.class);
    private final DepartmentPersistencePort persistence;

    public DepartmentApplicationService(DepartmentPersistencePort persistence) {
        this.persistence = persistence;
    }

    @Override
    public Department create(CreateDepartmentCommand command) {
        var department = new Department(null, command.name(), command.costCenterCode());
        var saved = persistence.save(department);
        log.info("department.create.succeeded departmentId={}", saved.id());
        return saved;
    }
}
