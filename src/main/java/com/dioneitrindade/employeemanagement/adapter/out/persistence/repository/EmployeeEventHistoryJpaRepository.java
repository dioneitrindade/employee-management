package com.dioneitrindade.employeemanagement.adapter.out.persistence.repository;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeEventHistoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeEventHistoryJpaRepository extends JpaRepository<EmployeeEventHistoryJpaEntity, Long> {
    boolean existsByEventId(String eventId);
}
