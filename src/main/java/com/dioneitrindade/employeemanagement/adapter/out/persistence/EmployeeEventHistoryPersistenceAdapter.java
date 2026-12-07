package com.dioneitrindade.employeemanagement.adapter.out.persistence;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeEventHistoryJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.EmployeeEventHistoryJpaRepository;
import com.dioneitrindade.employeemanagement.application.model.EmployeeEventHistory;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeeEventHistoryPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class EmployeeEventHistoryPersistenceAdapter implements EmployeeEventHistoryPort {
    private final EmployeeEventHistoryJpaRepository repository;

    public EmployeeEventHistoryPersistenceAdapter(EmployeeEventHistoryJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public boolean recordIfAbsent(EmployeeEventHistory event) {
        if (repository.existsByEventId(event.eventId())) {
            return false;
        }
        repository.saveAndFlush(new EmployeeEventHistoryJpaEntity(event.eventId(), event.eventType(),
                event.eventVersion(), event.employeeId(), event.previousStatus(), event.newStatus(),
                event.occurredAt(), Instant.now()));
        return true;
    }
}
