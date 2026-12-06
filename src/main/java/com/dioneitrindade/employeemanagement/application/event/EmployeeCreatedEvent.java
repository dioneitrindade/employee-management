package com.dioneitrindade.employeemanagement.application.event;

import java.time.Instant;

public record EmployeeCreatedEvent(
        String eventId,
        String eventType,
        int eventVersion,
        Instant occurredAt,
        Long employeeId
) implements EmployeeDomainEvent {
    public static final String TYPE = "EmployeeCreatedEvent";
    public static final int VERSION = 1;

    public EmployeeCreatedEvent(String eventId, Instant occurredAt, Long employeeId) {
        this(eventId, TYPE, VERSION, occurredAt, employeeId);
    }
}
