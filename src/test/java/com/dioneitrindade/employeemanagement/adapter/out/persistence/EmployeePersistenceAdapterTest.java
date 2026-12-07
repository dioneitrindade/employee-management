package com.dioneitrindade.employeemanagement.adapter.out.persistence;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.EmployeeJpaRepository;
import com.dioneitrindade.employeemanagement.domain.model.Employee;
import com.dioneitrindade.employeemanagement.domain.model.EmployeeStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmployeePersistenceAdapterTest {
    private final EmployeeJpaRepository repository = mock(EmployeeJpaRepository.class);
    private final EmployeePersistenceAdapter adapter = new EmployeePersistenceAdapter(repository);
    private final Instant createdAt = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void savesEmployeeAndMapsSavedEntityToDomain() {
        when(repository.save(any(EmployeeJpaEntity.class))).thenReturn(
                new EmployeeJpaEntity(7L, "Ada", "ada@example.test", 2L, 3L, createdAt, EmployeeStatus.ACTIVE));
        var result = adapter.save(employee(null));
        assertEquals(employee(7L), result);
        verify(repository).save(any(EmployeeJpaEntity.class));
    }

    @Test
    void returnsMappedEmployeeWhenFound() {
        when(repository.findById(7L)).thenReturn(Optional.of(
                new EmployeeJpaEntity(7L, "Ada", "ada@example.test", 2L, 3L, createdAt, EmployeeStatus.ACTIVE)));
        assertEquals(Optional.of(employee(7L)), adapter.findById(7L));
    }

    @Test
    void returnsEmptyWhenEmployeeIsMissing() {
        when(repository.findById(7L)).thenReturn(Optional.empty());
        assertTrue(adapter.findById(7L).isEmpty());
    }

    @Test
    void returnsMappedEmployeesForFindAll() {
        when(repository.findAll()).thenReturn(List.of(
                new EmployeeJpaEntity(7L, "Ada", "ada@example.test", 2L, 3L, createdAt, EmployeeStatus.ACTIVE)));
        assertEquals(List.of(employee(7L)), adapter.findAll());
        verify(repository).findAll();
    }

    @Test
    void returnsMappedEmployeesForDepartmentSearch() {
        when(repository.searchByDepartment("Engineering")).thenReturn(List.of(
                new EmployeeJpaEntity(7L, "Ada", "ada@example.test", 2L, 3L, createdAt, EmployeeStatus.ACTIVE)));
        assertEquals(List.of(employee(7L)), adapter.searchByDepartment("Engineering"));
        verify(repository).searchByDepartment("Engineering");
    }

    private Employee employee(Long id) {
        return new Employee(id, "Ada", "ada@example.test", 2L, 3L, createdAt, EmployeeStatus.ACTIVE);
    }
}
