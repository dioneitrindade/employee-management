package com.dioneitrindade.employeemanagement.application.port.out;

import java.time.Instant;

public record PendingEmployeeEvent(
        String eventId,
        String eventType,
        int eventVersion,
        Instant occurredAt,
        Long employeeId,
        String payload
) {
}
