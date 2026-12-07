package com.dioneitrindade.employeemanagement.adapter.out.persistence;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeEventHistoryJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.EmployeeEventHistoryJpaRepository;
import com.dioneitrindade.employeemanagement.application.model.EmployeeEventHistory;
import com.dioneitrindade.employeemanagement.domain.model.EmployeeStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmployeeEventHistoryPersistenceAdapterTest {
    private final EmployeeEventHistoryJpaRepository repository = mock(EmployeeEventHistoryJpaRepository.class);
    private final EmployeeEventHistoryPersistenceAdapter adapter =
            new EmployeeEventHistoryPersistenceAdapter(repository);
    private final EmployeeEventHistory event = new EmployeeEventHistory("event-1", "EmployeeStatusChangedEvent",
            1, 7L, EmployeeStatus.ACTIVE, EmployeeStatus.INACTIVE,
            java.time.Instant.parse("2026-01-01T00:00:00Z"));

    @Test
    void persistsEventAndReturnsTrueWhenEventIdIsNew() {
        when(repository.existsByEventId("event-1")).thenReturn(false);

        assertTrue(adapter.recordIfAbsent(event));

        verify(repository).saveAndFlush(any(EmployeeEventHistoryJpaEntity.class));
    }

    @Test
    void returnsFalseWithoutWritingWhenEventIdAlreadyExists() {
        when(repository.existsByEventId("event-1")).thenReturn(true);

        assertFalse(adapter.recordIfAbsent(event));

        verify(repository, never()).saveAndFlush(any(EmployeeEventHistoryJpaEntity.class));
    }
}
