package com.dioneitrindade.employeemanagement.adapter.out.messaging;

import com.dioneitrindade.employeemanagement.application.event.EmployeeCreatedEvent;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeeEventOutboxPort;
import com.dioneitrindade.employeemanagement.application.port.out.PendingEmployeeEvent;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmployeeEventOutboxPublisherTest {
    @Test
    void publishesOutboxEventWithEmployeeIdAsKeyThenMarksItPublished() {
        var outbox = mock(EmployeeEventOutboxPort.class);
        var kafka = mock(KafkaTemplate.class);
        var event = new PendingEmployeeEvent("event-1", EmployeeCreatedEvent.TYPE, 1,
                Instant.parse("2026-01-01T00:00:00Z"), 15L, "{\"eventId\":\"event-1\"}");
        when(outbox.findPending()).thenReturn(List.of(event));
        when(kafka.send("employee.created.v1", "15", event.payload()))
                .thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));

        new EmployeeEventOutboxPublisher(outbox, kafka,
                "employee.created.v1", "employee.status-changed.v1").publishPendingEvents();

        verify(outbox).markPublished("event-1");
    }

    @Test
    void doesNotMarkEventPublishedWhenKafkaSendFails() {
        var outbox = mock(EmployeeEventOutboxPort.class);
        var kafka = mock(KafkaTemplate.class);
        var event = new PendingEmployeeEvent("event-1", EmployeeCreatedEvent.TYPE, 1,
                Instant.parse("2026-01-01T00:00:00Z"), 15L, "{}");
        when(outbox.findPending()).thenReturn(List.of(event));
        when(kafka.send("employee.created.v1", "15", event.payload()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker unavailable")));

        new EmployeeEventOutboxPublisher(outbox, kafka,
                "employee.created.v1", "employee.status-changed.v1").publishPendingEvents();

        verify(outbox, never()).markPublished("event-1");
    }
}
