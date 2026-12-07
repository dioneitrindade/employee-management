package com.dioneitrindade.employeemanagement.application.event;

import java.time.Instant;

public interface EmployeeDomainEvent {
    String eventId();
    String eventType();
    int eventVersion();
    Instant occurredAt();
    Long employeeId();
}
