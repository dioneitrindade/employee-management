package com.dioneitrindade.employeemanagement.adapter.in.messaging;

import com.dioneitrindade.employeemanagement.application.event.EmployeeCreatedEvent;
import com.dioneitrindade.employeemanagement.application.event.EmployeeStatusChangedEvent;
import com.dioneitrindade.employeemanagement.application.model.EmployeeEventHistory;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeeEventHistoryPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EmployeeEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(EmployeeEventConsumer.class);
    private final ObjectMapper objectMapper;
    private final EmployeeEventHistoryPort history;

    public EmployeeEventConsumer(ObjectMapper objectMapper, EmployeeEventHistoryPort history) {
        this.objectMapper = objectMapper;
        this.history = history;
    }

    @KafkaListener(topics = "${app.kafka.topics.employee-created:employee.created.v1}")
    public void consumeCreated(String payload) {
        var started = System.nanoTime();
        try {
            var event = objectMapper.readValue(payload, EmployeeCreatedEvent.class);
            validate(event.eventId(), event.eventType(), event.eventVersion(), event.occurredAt(), event.employeeId());
            var inserted = history.recordIfAbsent(new EmployeeEventHistory(event.eventId(), event.eventType(),
                    event.eventVersion(), event.employeeId(), null, null, event.occurredAt()));
            log.info("employee.event.consumed eventType={} eventId={} employeeId={} result={} durationMs={}",
                    event.eventType(), event.eventId(), event.employeeId(), inserted ? "persisted" : "duplicate",
                    elapsedMillis(started));
        } catch (Exception exception) {
            log.error("employee.event.failed type=EmployeeCreatedEvent durationMs={}", elapsedMillis(started), exception);
            throw new IllegalStateException("Failed to process EmployeeCreatedEvent", exception);
        }
    }

    @KafkaListener(topics = "${app.kafka.topics.employee-status-changed:employee.status-changed.v1}")
    public void consumeStatusChanged(String payload) {
        var started = System.nanoTime();
        try {
            var event = objectMapper.readValue(payload, EmployeeStatusChangedEvent.class);
            validate(event.eventId(), event.eventType(), event.eventVersion(), event.occurredAt(), event.employeeId());
            if (event.previousStatus() == null || event.newStatus() == null) {
                throw new IllegalArgumentException("Status transition is required");
            }
            var inserted = history.recordIfAbsent(new EmployeeEventHistory(event.eventId(), event.eventType(),
                    event.eventVersion(), event.employeeId(), event.previousStatus(), event.newStatus(),
                    event.occurredAt()));
            log.info("employee.event.consumed eventType={} eventId={} employeeId={} previousStatus={} newStatus={} result={} durationMs={}",
                    event.eventType(), event.eventId(), event.employeeId(), event.previousStatus(),
                    event.newStatus(), inserted ? "persisted" : "duplicate", elapsedMillis(started));
        } catch (Exception exception) {
            log.error("employee.event.failed type=EmployeeStatusChangedEvent durationMs={}", elapsedMillis(started), exception);
            throw new IllegalStateException("Failed to process EmployeeStatusChangedEvent", exception);
        }
    }

    private void validate(String eventId, String eventType, int version,
                          java.time.Instant occurredAt, Long employeeId) {
        if (eventId == null || eventId.isBlank() || eventType == null || version != 1
                || occurredAt == null || employeeId == null) {
            throw new IllegalArgumentException("Invalid employee event envelope");
        }
    }

    private long elapsedMillis(long started) {
        return (System.nanoTime() - started) / 1_000_000;
    }
}
