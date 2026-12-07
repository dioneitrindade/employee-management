package com.dioneitrindade.employeemanagement.application.port.out;

import com.dioneitrindade.employeemanagement.domain.model.Department;

import java.util.Optional;

public interface DepartmentPersistencePort {
    Department save(Department department);
    Optional<Department> findById(Long id);
}
