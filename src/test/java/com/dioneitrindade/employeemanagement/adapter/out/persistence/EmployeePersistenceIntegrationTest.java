package com.dioneitrindade.employeemanagement.adapter.out.persistence;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeEventHistoryJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.EmployeeEventHistoryJpaRepository;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.EmployeeJpaRepository;
import com.dioneitrindade.employeemanagement.domain.model.EmployeeStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class EmployeePersistenceIntegrationTest {
    private static final long SEEDED_DEPARTMENT_ID = 9001L;
    private static final long SEEDED_POSITION_ID = 9011L;

    @Autowired
    private EmployeeJpaRepository employeeRepository;

    @Autowired
    private EmployeeEventHistoryJpaRepository historyRepository;

    @Test
    void persistsEmployeeAndReadsItBackFromH2() {
        var now = Instant.parse("2026-01-01T00:00:00Z");
        var saved = employeeRepository.saveAndFlush(new EmployeeJpaEntity(null, "Ada", "ada@example.test",
                SEEDED_DEPARTMENT_ID, SEEDED_POSITION_ID, now, EmployeeStatus.ACTIVE));

        var reloaded = employeeRepository.findById(saved.getId()).orElseThrow();

        assertEquals("Ada", reloaded.getName());
        assertEquals(EmployeeStatus.ACTIVE, reloaded.getStatus());
        assertEquals(now, reloaded.getCreatedAt());
        assertEquals(SEEDED_DEPARTMENT_ID, reloaded.getDepartmentId());
        assertEquals(SEEDED_POSITION_ID, reloaded.getPositionId());
    }

    @Test
    void listsSeededEmployeesAndCreatedEmployees() {
        var now = Instant.parse("2026-01-01T00:00:00Z");
        employeeRepository.saveAndFlush(new EmployeeJpaEntity(null, "Ada", "ada@example.test",
                SEEDED_DEPARTMENT_ID, SEEDED_POSITION_ID, now, EmployeeStatus.ACTIVE));

        assertTrue(employeeRepository.findAll().size() >= 3);
    }

    @Test
    void searchesEmployeesByDepartmentNameIgnoringCase() {
        var now = Instant.parse("2026-01-01T00:00:00Z");
        employeeRepository.saveAndFlush(new EmployeeJpaEntity(null, "Ada", "ada@example.test",
                SEEDED_DEPARTMENT_ID, SEEDED_POSITION_ID, now, EmployeeStatus.ACTIVE));

        assertTrue(employeeRepository.searchByDepartment("engineering test").stream()
                .anyMatch(employee -> "Ada".equals(employee.getName())));
    }

    @Test
    void enforcesUniqueEventIdForHistoryRecordsInDatabase() {
        var now = Instant.parse("2026-01-01T00:00:00Z");
        historyRepository.saveAndFlush(new EmployeeEventHistoryJpaEntity("event-unique", "EmployeeCreatedEvent",
                1, 7L, null, null, now, now));

        assertThrows(DataIntegrityViolationException.class, () -> historyRepository.saveAndFlush(
                new EmployeeEventHistoryJpaEntity("event-unique", "EmployeeCreatedEvent", 1, 7L,
                        null, null, now, now)));
    }
}
