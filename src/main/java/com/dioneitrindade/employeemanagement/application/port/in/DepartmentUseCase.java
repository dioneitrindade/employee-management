package com.dioneitrindade.employeemanagement.application.port.in;

import com.dioneitrindade.employeemanagement.domain.model.Department;

public interface DepartmentUseCase {
    Department create(CreateDepartmentCommand command);
}
