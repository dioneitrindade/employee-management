package com.dioneitrindade.employeemanagement.application.model;

import com.dioneitrindade.employeemanagement.domain.model.EmployeeStatus;

import java.time.Instant;

public record EmployeeEventHistory(
        String eventId,
        String eventType,
        int eventVersion,
        Long employeeId,
        EmployeeStatus previousStatus,
        EmployeeStatus newStatus,
        Instant occurredAt
) {
}
