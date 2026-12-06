package com.dioneitrindade.employeemanagement.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class DomainModelTest {
    @Test
    void employeeRecordProvidesValueEqualityAndPreservesFields() {
        var createdAt = Instant.parse("2026-01-01T00:00:00Z");
        var employee = new Employee(1L, "Ada", "ada@example.test", 2L, 3L, createdAt, EmployeeStatus.ACTIVE);

        assertEquals(employee, new Employee(1L, "Ada", "ada@example.test", 2L, 3L, createdAt,
                EmployeeStatus.ACTIVE));
        assertNotEquals(employee, new Employee(1L, "Ada", "ada@example.test", 2L, 3L, createdAt,
                EmployeeStatus.INACTIVE));
    }

    @Test
    void departmentAndPositionRecordsPreserveTheirValues() {
        var department = new Department(4L, "Engineering", "CC-10");
        var position = new Position(5L, "Developer", PositionLevel.JUNIOR);

        assertEquals("CC-10", department.costCenterCode());
        assertEquals(PositionLevel.JUNIOR, position.level());
    }
}
