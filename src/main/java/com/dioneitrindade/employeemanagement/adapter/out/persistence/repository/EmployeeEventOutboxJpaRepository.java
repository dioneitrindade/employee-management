package com.dioneitrindade.employeemanagement.adapter.out.persistence.repository;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeEventOutboxJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeEventOutboxJpaRepository extends JpaRepository<EmployeeEventOutboxJpaEntity, String> {
    List<EmployeeEventOutboxJpaEntity> findTop50ByPublishedAtIsNullOrderByOccurredAtAsc();
}
