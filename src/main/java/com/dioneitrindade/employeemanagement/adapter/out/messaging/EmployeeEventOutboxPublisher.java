package com.dioneitrindade.employeemanagement.adapter.out.messaging;

import com.dioneitrindade.employeemanagement.application.event.EmployeeCreatedEvent;
import com.dioneitrindade.employeemanagement.application.event.EmployeeStatusChangedEvent;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeeEventOutboxPort;
import com.dioneitrindade.employeemanagement.application.port.out.PendingEmployeeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class EmployeeEventOutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(EmployeeEventOutboxPublisher.class);
    private final EmployeeEventOutboxPort outbox;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String employeeCreatedTopic;
    private final String employeeStatusChangedTopic;

    public EmployeeEventOutboxPublisher(EmployeeEventOutboxPort outbox,
                                        KafkaTemplate<String, String> kafkaTemplate,
                                        @Value("${app.kafka.topics.employee-created:employee.created.v1}") String employeeCreatedTopic,
                                        @Value("${app.kafka.topics.employee-status-changed:employee.status-changed.v1}") String employeeStatusChangedTopic) {
        this.outbox = outbox;
        this.kafkaTemplate = kafkaTemplate;
        this.employeeCreatedTopic = employeeCreatedTopic;
        this.employeeStatusChangedTopic = employeeStatusChangedTopic;
    }

    @Scheduled(fixedDelayString = "${app.kafka.outbox.poll-interval-ms:1000}")
    public void publishPendingEvents() {
        for (PendingEmployeeEvent event : outbox.findPending()) {
            var topic = topicFor(event);
            var started = System.nanoTime();
            try {
                log.atInfo()
                        .addKeyValue("event", "kafka.message.publish.started")
                        .addKeyValue("messaging.system", "kafka")
                        .addKeyValue("messaging.destination.name", topic)
                        .addKeyValue("event.type", event.eventType())
                        .addKeyValue("event.id", event.eventId())
                        .log("Publishing employee event");
                var result = kafkaTemplate.send(topic, event.employeeId().toString(), event.payload())
                        .get(10, TimeUnit.SECONDS);
                outbox.markPublished(event.eventId());
                log.atInfo()
                        .addKeyValue("event", "kafka.message.published")
                        .addKeyValue("messaging.system", "kafka")
                        .addKeyValue("messaging.destination.name", topic)
                        .addKeyValue("messaging.kafka.partition", result.getRecordMetadata().partition())
                        .addKeyValue("messaging.kafka.offset", result.getRecordMetadata().offset())
                        .addKeyValue("event.type", event.eventType())
                        .addKeyValue("event.id", event.eventId())
                        .addKeyValue("employee.id", event.employeeId())
                        .addKeyValue("duration_ms", (System.nanoTime() - started) / 1_000_000)
                        .addKeyValue("outcome", "success")
                        .log("Employee event published");
            } catch (Exception exception) {
                log.atError()
                        .addKeyValue("event", "kafka.message.publish.failed")
                        .addKeyValue("messaging.system", "kafka")
                        .addKeyValue("messaging.destination.name", topic)
                        .addKeyValue("event.type", event.eventType())
                        .addKeyValue("event.id", event.eventId())
                        .addKeyValue("employee.id", event.employeeId())
                        .addKeyValue("duration_ms", (System.nanoTime() - started) / 1_000_000)
                        .addKeyValue("outcome", "error")
                        .setCause(exception)
                        .log("Employee event publication failed");
                return;
            }
        }
    }

    private String topicFor(PendingEmployeeEvent event) {
        return switch (event.eventType()) {
            case EmployeeCreatedEvent.TYPE -> employeeCreatedTopic;
            case EmployeeStatusChangedEvent.TYPE -> employeeStatusChangedTopic;
            default -> throw new IllegalArgumentException("Unsupported employee event type: " + event.eventType());
        };
    }
}
