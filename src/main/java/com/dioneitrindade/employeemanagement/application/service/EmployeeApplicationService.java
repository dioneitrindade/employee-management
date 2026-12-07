package com.dioneitrindade.employeemanagement.application.service;

import com.dioneitrindade.employeemanagement.application.event.EmployeeCreatedEvent;
import com.dioneitrindade.employeemanagement.application.event.EmployeeStatusChangedEvent;
import com.dioneitrindade.employeemanagement.application.port.in.CreateEmployeeCommand;
import com.dioneitrindade.employeemanagement.application.port.in.EmployeeUseCase;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeeEventOutboxPort;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeePersistencePort;
import com.dioneitrindade.employeemanagement.domain.model.Employee;
import com.dioneitrindade.employeemanagement.domain.model.EmployeeStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class EmployeeApplicationService implements EmployeeUseCase {

    private static final Logger log = LoggerFactory.getLogger(EmployeeApplicationService.class);
    private final EmployeePersistencePort persistence;
    private final EmployeeEventOutboxPort eventOutbox;

    public EmployeeApplicationService(EmployeePersistencePort persistence, EmployeeEventOutboxPort eventOutbox) {
        this.persistence = persistence;
        this.eventOutbox = eventOutbox;
    }

    @Override
    @Transactional
    public Employee create(CreateEmployeeCommand command) {
        var employee = new Employee(null, command.name(), command.email(), command.departmentId(),
                command.positionId(), Instant.now(), command.status());
        var saved = persistence.save(employee);
        eventOutbox.append(new EmployeeCreatedEvent(UUID.randomUUID().toString(), Instant.now(), saved.id()));
        log.info("employee.create.succeeded employeeId={} status={}", saved.id(), saved.status());
        return saved;
    }

    @Override
    public List<Employee> findAll() {
        return persistence.findAll();
    }

    @Override
    public List<Employee> searchByDepartment(String department) {
        log.debug("employee.search.started department={}", department);
        return persistence.searchByDepartment(department);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        persistence.findById(id).ifPresent(employee -> {
            if (employee.status() != EmployeeStatus.ACTIVE) {
                log.info("employee.deactivation.skipped employeeId={} status={}", id, employee.status());
                return;
            }
            var inactive = new Employee(employee.id(), employee.name(), employee.email(), employee.departmentId(),
                    employee.positionId(), employee.createdAt(), EmployeeStatus.INACTIVE);
            var saved = persistence.save(inactive);
            eventOutbox.append(new EmployeeStatusChangedEvent(UUID.randomUUID().toString(), Instant.now(),
                    saved.id(), employee.status(), saved.status()));
            log.info("employee.deactivation.succeeded employeeId={}", id);
        });
    }
}
