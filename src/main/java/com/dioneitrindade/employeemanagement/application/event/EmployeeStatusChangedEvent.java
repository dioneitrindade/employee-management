package com.dioneitrindade.employeemanagement.application.event;

import com.dioneitrindade.employeemanagement.domain.model.EmployeeStatus;

import java.time.Instant;

public record EmployeeStatusChangedEvent(
        String eventId,
        String eventType,
        int eventVersion,
        Instant occurredAt,
        Long employeeId,
        EmployeeStatus previousStatus,
        EmployeeStatus newStatus
) implements EmployeeDomainEvent {
    public static final String TYPE = "EmployeeStatusChangedEvent";
    public static final int VERSION = 1;

    public EmployeeStatusChangedEvent(String eventId, Instant occurredAt, Long employeeId,
                                      EmployeeStatus previousStatus, EmployeeStatus newStatus) {
        this(eventId, TYPE, VERSION, occurredAt, employeeId, previousStatus, newStatus);
    }
}
