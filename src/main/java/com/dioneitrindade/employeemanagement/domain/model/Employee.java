package com.dioneitrindade.employeemanagement.domain.model;

import java.time.Instant;

public record Employee(
        Long id,
        String name,
        String email,
        Long departmentId,
        Long positionId,
        Instant createdAt,
        EmployeeStatus status
) {
}
