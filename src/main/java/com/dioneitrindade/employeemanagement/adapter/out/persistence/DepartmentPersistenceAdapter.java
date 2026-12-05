package com.dioneitrindade.employeemanagement.adapter.out.persistence;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.DepartmentJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.DepartmentJpaRepository;
import com.dioneitrindade.employeemanagement.application.port.out.DepartmentPersistencePort;
import com.dioneitrindade.employeemanagement.domain.model.Department;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DepartmentPersistenceAdapter implements DepartmentPersistencePort {

    private final DepartmentJpaRepository repository;

    public DepartmentPersistenceAdapter(DepartmentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Department save(Department department) {
        return toDomain(repository.save(new DepartmentJpaEntity(
                department.id(), department.name(), department.costCenterCode())));
    }

    @Override
    public Optional<Department> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    private Department toDomain(DepartmentJpaEntity entity) {
        return new Department(entity.getId(), entity.getName(), entity.getCostCenterCode());
    }
}
