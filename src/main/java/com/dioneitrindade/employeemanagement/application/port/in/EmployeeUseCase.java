package com.dioneitrindade.employeemanagement.application.port.in;

import com.dioneitrindade.employeemanagement.domain.model.Employee;

import java.util.List;

public interface EmployeeUseCase {
    Employee create(CreateEmployeeCommand command);
    List<Employee> findAll();
    List<Employee> searchByDepartment(String department);
    void delete(Long id);
}
