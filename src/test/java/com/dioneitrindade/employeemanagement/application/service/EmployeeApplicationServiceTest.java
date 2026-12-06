package com.dioneitrindade.employeemanagement.application.service;

import com.dioneitrindade.employeemanagement.application.event.EmployeeCreatedEvent;
import com.dioneitrindade.employeemanagement.application.event.EmployeeStatusChangedEvent;
import com.dioneitrindade.employeemanagement.application.port.in.CreateEmployeeCommand;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeeEventOutboxPort;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeePersistencePort;
import com.dioneitrindade.employeemanagement.domain.model.Employee;
import com.dioneitrindade.employeemanagement.domain.model.EmployeeStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmployeeApplicationServiceTest {
    private EmployeePersistencePort persistence;
    private EmployeeEventOutboxPort outbox;
    private EmployeeApplicationService service;

    @BeforeEach
    void setUp() {
        persistence = mock(EmployeePersistencePort.class);
        outbox = mock(EmployeeEventOutboxPort.class);
        service = new EmployeeApplicationService(persistence, outbox);
    }

    @Test
    void appendsCreatedEventAfterSuccessfulPersistence() {
        when(persistence.save(any(Employee.class))).thenReturn(employee(7L, EmployeeStatus.ACTIVE));

        service.create(new CreateEmployeeCommand("Ada", "ada@example.test", 2L, 3L, EmployeeStatus.ACTIVE));

        verify(outbox).append(any(EmployeeCreatedEvent.class));
    }

    @Test
    void doesNotAppendCreatedEventWhenPersistenceFails() {
        when(persistence.save(any(Employee.class))).thenThrow(new IllegalStateException("persistence failed"));

        assertThrows(IllegalStateException.class, () -> service.create(
                new CreateEmployeeCommand("Ada", "ada@example.test", 2L, 3L, EmployeeStatus.ACTIVE)));

        verify(outbox, never()).append(any(EmployeeCreatedEvent.class));
    }

    @Test
    void appendsStatusChangedEventOnlyForActiveToInactiveTransition() {
        when(persistence.findById(7L)).thenReturn(Optional.of(employee(7L, EmployeeStatus.ACTIVE)));
        when(persistence.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.delete(7L);

        verify(outbox).append(any(EmployeeStatusChangedEvent.class));
    }

    @Test
    void doesNotAppendStatusEventForAlreadyInactiveEmployee() {
        when(persistence.findById(7L)).thenReturn(Optional.of(employee(7L, EmployeeStatus.INACTIVE)));

        service.delete(7L);

        verify(persistence, never()).save(any(Employee.class));
        verify(outbox, never()).append(any(EmployeeStatusChangedEvent.class));
    }

    private Employee employee(Long id, EmployeeStatus status) {
        return new Employee(id, "Ada", "ada@example.test", 2L, 3L,
                Instant.parse("2026-01-01T00:00:00Z"), status);
    }
}
