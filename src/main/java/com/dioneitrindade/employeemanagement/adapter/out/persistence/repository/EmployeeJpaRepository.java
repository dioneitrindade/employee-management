package com.dioneitrindade.employeemanagement.adapter.out.persistence.repository;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeJpaRepository extends JpaRepository<EmployeeJpaEntity, Long> {
}
