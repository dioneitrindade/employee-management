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
            try {
                kafkaTemplate.send(topicFor(event), event.employeeId().toString(), event.payload())
                        .get(10, TimeUnit.SECONDS);
                outbox.markPublished(event.eventId());
                log.info("employee.event.published eventType={} eventId={} employeeId={}",
                        event.eventType(), event.eventId(), event.employeeId());
            } catch (Exception exception) {
                log.error("employee.event.publish.failed eventType={} eventId={} employeeId={}",
                        event.eventType(), event.eventId(), event.employeeId(), exception);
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
