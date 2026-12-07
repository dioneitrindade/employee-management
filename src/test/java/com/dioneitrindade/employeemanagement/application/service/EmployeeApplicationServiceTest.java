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
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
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
        var result = service.create(new CreateEmployeeCommand("Ada", "ada@example.test", 2L, 3L, EmployeeStatus.ACTIVE));
        assertEquals(7L, result.id());
        var captor = ArgumentCaptor.forClass(EmployeeCreatedEvent.class);
        InOrder order = inOrder(persistence, outbox);
        order.verify(persistence).save(any(Employee.class));
        order.verify(outbox).append(captor.capture());
        assertNotNull(captor.getValue().eventId());
        assertEquals(EmployeeCreatedEvent.TYPE, captor.getValue().eventType());
        assertEquals(EmployeeCreatedEvent.VERSION, captor.getValue().eventVersion());
        assertEquals(7L, captor.getValue().employeeId());
        assertNotNull(captor.getValue().occurredAt());
    }

    @Test
    void doesNotAppendCreatedEventWhenPersistenceFails() {
        when(persistence.save(any(Employee.class))).thenThrow(new IllegalStateException("persistence failed"));
        assertThrows(IllegalStateException.class, () -> service.create(
                new CreateEmployeeCommand("Ada", "ada@example.test", 2L, 3L, EmployeeStatus.ACTIVE)));
        verify(outbox, never()).append(any());
    }

    @Test
    void appendsStatusChangedEventAfterActiveEmployeeIsPersistedAsInactive() {
        when(persistence.findById(7L)).thenReturn(Optional.of(employee(7L, EmployeeStatus.ACTIVE)));
        when(persistence.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));
        service.delete(7L);
        var captor = ArgumentCaptor.forClass(EmployeeStatusChangedEvent.class);
        InOrder order = inOrder(persistence, outbox);
        order.verify(persistence).save(any(Employee.class));
        order.verify(outbox).append(captor.capture());
        assertEquals(EmployeeStatus.ACTIVE, captor.getValue().previousStatus());
        assertEquals(EmployeeStatus.INACTIVE, captor.getValue().newStatus());
        assertEquals(7L, captor.getValue().employeeId());
    }

    @Test
    void doesNotAppendStatusEventForAlreadyInactiveEmployee() {
        when(persistence.findById(7L)).thenReturn(Optional.of(employee(7L, EmployeeStatus.INACTIVE)));
        service.delete(7L);
        verify(persistence, never()).save(any(Employee.class));
        verify(outbox, never()).append(any());
    }

    @Test
    void doesNothingWhenEmployeeDoesNotExist() {
        when(persistence.findById(7L)).thenReturn(Optional.empty());
        service.delete(7L);
        verify(persistence, never()).save(any(Employee.class));
        verify(outbox, never()).append(any());
    }

    @Test
    void doesNotAppendStatusEventWhenDeactivationPersistenceFails() {
        when(persistence.findById(7L)).thenReturn(Optional.of(employee(7L, EmployeeStatus.ACTIVE)));
        when(persistence.save(any(Employee.class))).thenThrow(new IllegalStateException("persistence failed"));
        assertThrows(IllegalStateException.class, () -> service.delete(7L));
        verify(outbox, never()).append(any());
    }

    @Test
    void returnsAllEmployeesFromPersistence() {
        var employees = List.of(employee(7L, EmployeeStatus.ACTIVE));
        when(persistence.findAll()).thenReturn(employees);
        assertEquals(employees, service.findAll());
        verify(persistence).findAll();
    }

    @Test
    void returnsEmployeesFilteredByDepartment() {
        var employees = List.of(employee(7L, EmployeeStatus.ACTIVE));
        when(persistence.searchByDepartment("Engineering")).thenReturn(employees);
        assertEquals(employees, service.searchByDepartment("Engineering"));
        verify(persistence).searchByDepartment("Engineering");
    }

    private Employee employee(Long id, EmployeeStatus status) {
        return new Employee(id, "Ada", "ada@example.test", 2L, 3L,
                Instant.parse("2026-01-01T00:00:00Z"), status);
    }
}
