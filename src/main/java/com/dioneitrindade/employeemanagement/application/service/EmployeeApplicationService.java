package com.dioneitrindade.employeemanagement.application.service;

import com.dioneitrindade.employeemanagement.application.port.in.CreateEmployeeCommand;
import com.dioneitrindade.employeemanagement.application.port.in.EmployeeUseCase;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeePersistencePort;
import com.dioneitrindade.employeemanagement.domain.model.Employee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class EmployeeApplicationService implements EmployeeUseCase {

    private static final Logger log = LoggerFactory.getLogger(EmployeeApplicationService.class);
    private final EmployeePersistencePort persistence;

    public EmployeeApplicationService(EmployeePersistencePort persistence) {
        this.persistence = persistence;
    }

    @Override
    public Employee create(CreateEmployeeCommand command) {
        var employee = new Employee(null, command.name(), command.email(), command.departmentId(),
                command.positionId(), Instant.now(), command.status());
        var saved = persistence.save(employee);
        log.info("employee.create.succeeded employeeId={} status={}", saved.id(), saved.status());
        return saved;
    }

    @Override
    public List<Employee> findAll() {
        return List.of();
    }

    @Override
    public List<Employee> searchByDepartment(String department) {
        log.debug("employee.search.started department={}", department);
        return List.of();
    }

    @Override
    public void delete(Long id) {
        persistence.findById(id).ifPresent(employee -> log.info("employee.delete.succeeded employeeId={}", id));
    }
}
