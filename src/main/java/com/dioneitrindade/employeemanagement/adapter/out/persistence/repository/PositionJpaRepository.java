package com.dioneitrindade.employeemanagement.adapter.out.persistence.repository;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.PositionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PositionJpaRepository extends JpaRepository<PositionJpaEntity, Long> {
}
