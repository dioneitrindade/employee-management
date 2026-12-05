package com.dioneitrindade.employeemanagement.application.port.out;

import com.dioneitrindade.employeemanagement.domain.model.Employee;

import java.util.Optional;

public interface EmployeePersistencePort {
    Employee save(Employee employee);
    Optional<Employee> findById(Long id);
}
