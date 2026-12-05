package com.dioneitrindade.employeemanagement.adapter.out.persistence.repository;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.DepartmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentJpaRepository extends JpaRepository<DepartmentJpaEntity, Long> {
}
