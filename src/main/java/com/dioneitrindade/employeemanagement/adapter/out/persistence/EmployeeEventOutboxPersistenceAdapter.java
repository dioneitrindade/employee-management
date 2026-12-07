package com.dioneitrindade.employeemanagement.adapter.out.persistence;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeEventOutboxJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.EmployeeEventOutboxJpaRepository;
import com.dioneitrindade.employeemanagement.application.event.EmployeeDomainEvent;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeeEventOutboxPort;
import com.dioneitrindade.employeemanagement.application.port.out.PendingEmployeeEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class EmployeeEventOutboxPersistenceAdapter implements EmployeeEventOutboxPort {
    private final EmployeeEventOutboxJpaRepository repository;
    private final ObjectMapper objectMapper;

    public EmployeeEventOutboxPersistenceAdapter(EmployeeEventOutboxJpaRepository repository,
                                                 ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void append(EmployeeDomainEvent event) {
        try {
            var payload = objectMapper.writeValueAsString(event);
            repository.save(new EmployeeEventOutboxJpaEntity(event.eventId(), event.eventType(),
                    event.eventVersion(), event.occurredAt(), event.employeeId(), payload));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize employee event", exception);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingEmployeeEvent> findPending() {
        return repository.findTop50ByPublishedAtIsNullOrderByOccurredAtAsc().stream()
                .map(event -> new PendingEmployeeEvent(event.getEventId(), event.getEventType(),
                        event.getEventVersion(), event.getOccurredAt(), event.getEmployeeId(), event.getPayload()))
                .toList();
    }

    @Override
    @Transactional
    public void markPublished(String eventId) {
        repository.findById(eventId).ifPresent(event -> event.markPublished(Instant.now()));
    }
}
