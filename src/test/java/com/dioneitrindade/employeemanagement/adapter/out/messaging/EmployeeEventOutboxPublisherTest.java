package com.dioneitrindade.employeemanagement.adapter.out.messaging;

import com.dioneitrindade.employeemanagement.application.event.EmployeeCreatedEvent;
import com.dioneitrindade.employeemanagement.application.event.EmployeeStatusChangedEvent;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeeEventOutboxPort;
import com.dioneitrindade.employeemanagement.application.port.out.PendingEmployeeEvent;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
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
    private EmployeeEventOutboxPort outbox;
    private KafkaTemplate<String, String> kafka;

    @BeforeEach
    void setUp() {
        outbox = mock(EmployeeEventOutboxPort.class);
        kafka = mock(KafkaTemplate.class);
    }

    @Test
    void publishesCreatedEventWithEmployeeIdKeyAndMarksPublished() {
        var event = pendingCreated("event-1", 15L);
        var sendResult = sendResult("employee.created.v1", 2, 42L);
        when(outbox.findPending()).thenReturn(List.of(event));
        when(kafka.send("employee.created.v1", "15", event.payload()))
                .thenReturn(CompletableFuture.completedFuture(sendResult));

        publisher().publishPendingEvents();

        verify(kafka).send("employee.created.v1", "15", event.payload());
        verify(outbox).markPublished("event-1");
    }

    @Test
    void publishesStatusChangedEventToStatusTopic() {
        var event = new PendingEmployeeEvent("event-2", EmployeeStatusChangedEvent.TYPE, 1,
                Instant.parse("2026-01-01T00:00:00Z"), 16L, "{statusChanged:true}");
        var sendResult = sendResult("employee.status-changed.v1", 1, 43L);
        when(outbox.findPending()).thenReturn(List.of(event));
        when(kafka.send("employee.status-changed.v1", "16", event.payload()))
                .thenReturn(CompletableFuture.completedFuture(sendResult));

        publisher().publishPendingEvents();

        verify(kafka).send("employee.status-changed.v1", "16", event.payload());
        verify(outbox).markPublished("event-2");
    }

    @Test
    void doesNotMarkPublishedWhenKafkaSendFails() {
        var event = pendingCreated("event-3", 17L);
        when(outbox.findPending()).thenReturn(List.of(event));
        when(kafka.send("employee.created.v1", "17", event.payload()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker unavailable")));

        publisher().publishPendingEvents();

        verify(outbox, never()).markPublished("event-3");
    }

    @Test
    void stopsProcessingRemainingEventsAfterFailure() {
        var first = pendingCreated("event-4", 18L);
        var second = pendingCreated("event-5", 19L);
        when(outbox.findPending()).thenReturn(List.of(first, second));
        when(kafka.send("employee.created.v1", "18", first.payload()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker unavailable")));

        publisher().publishPendingEvents();

        verify(kafka, never()).send("employee.created.v1", "19", second.payload());
    }

    private EmployeeEventOutboxPublisher publisher() {
        return new EmployeeEventOutboxPublisher(outbox, kafka,
                "employee.created.v1", "employee.status-changed.v1");
    }

    private PendingEmployeeEvent pendingCreated(String eventId, Long employeeId) {
        return new PendingEmployeeEvent(eventId, EmployeeCreatedEvent.TYPE, 1,
                Instant.parse("2026-01-01T00:00:00Z"), employeeId, "{\"eventId\":\"" + eventId + "\"}");
    }

    private SendResult<String, String> sendResult(String topic, int partition, long offset) {
        var producerRecord = new ProducerRecord<String, String>(topic, 0, "key", "payload");
        var metadata = new RecordMetadata(new TopicPartition(topic, partition), 0L, offset, 0L,
                producerRecord.serializedKeySize(), producerRecord.serializedValueSize());
        return new SendResult<>(producerRecord, metadata);
    }
}
