package com.dioneitrindade.employeemanagement.adapter.out.persistence;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.EmployeeJpaRepository;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeePersistencePort;
import com.dioneitrindade.employeemanagement.domain.model.Employee;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class EmployeePersistenceAdapter implements EmployeePersistencePort {

    private final EmployeeJpaRepository repository;

    public EmployeePersistenceAdapter(EmployeeJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Employee save(Employee employee) {
        var saved = repository.save(toJpaEntity(employee));
        return toDomain(saved);
    }

    @Override
    public Optional<Employee> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Employee> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Employee> searchByDepartment(String department) {
        return repository.searchByDepartment(department).stream().map(this::toDomain).toList();
    }

    private EmployeeJpaEntity toJpaEntity(Employee employee) {
        return new EmployeeJpaEntity(employee.id(), employee.name(), employee.email(), employee.departmentId(),
                employee.positionId(), employee.createdAt(), employee.status());
    }

    private Employee toDomain(EmployeeJpaEntity entity) {
        return new Employee(entity.getId(), entity.getName(), entity.getEmail(), entity.getDepartmentId(),
                entity.getPositionId(), entity.getCreatedAt(), entity.getStatus());
    }
}
