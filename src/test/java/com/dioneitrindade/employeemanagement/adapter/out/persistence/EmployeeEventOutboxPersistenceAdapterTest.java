package com.dioneitrindade.employeemanagement.adapter.out.persistence;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeEventOutboxJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.EmployeeEventOutboxJpaRepository;
import com.dioneitrindade.employeemanagement.application.event.EmployeeCreatedEvent;
import com.dioneitrindade.employeemanagement.application.port.out.PendingEmployeeEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmployeeEventOutboxPersistenceAdapterTest {
    private final EmployeeEventOutboxJpaRepository repository = mock(EmployeeEventOutboxJpaRepository.class);
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private final EmployeeEventOutboxPersistenceAdapter adapter =
            new EmployeeEventOutboxPersistenceAdapter(repository, objectMapper);

    @Test
    void serializesAndPersistsDomainEvent() throws Exception {
        var event = new EmployeeCreatedEvent("event-1", Instant.parse("2026-01-01T00:00:00Z"), 7L);

        adapter.append(event);

        var captor = org.mockito.ArgumentCaptor.forClass(EmployeeEventOutboxJpaEntity.class);
        verify(repository).save(captor.capture());
        assertEquals("event-1", captor.getValue().getEventId());
        assertEquals(EmployeeCreatedEvent.TYPE, captor.getValue().getEventType());
        assertEquals(7L, captor.getValue().getEmployeeId());
        assertEquals("event-1", objectMapper.readTree(captor.getValue().getPayload()).get("eventId").asText());
    }

    @Test
    void wrapsSerializationFailure() throws Exception {
        var mapper = mock(ObjectMapper.class);
        when(mapper.writeValueAsString(any(Object.class))).thenThrow(new JsonProcessingException("serialization error") { });
        var failingAdapter = new EmployeeEventOutboxPersistenceAdapter(repository, mapper);

        assertThrows(IllegalStateException.class, () -> failingAdapter.append(
                new EmployeeCreatedEvent("event-1", Instant.EPOCH, 7L)));
        verify(repository, never()).save(any(EmployeeEventOutboxJpaEntity.class));
    }

    @Test
    void mapsPendingEntitiesToPortModels() {
        var occurredAt = Instant.parse("2026-01-01T00:00:00Z");
        var entity = new EmployeeEventOutboxJpaEntity("event-1", EmployeeCreatedEvent.TYPE, 1,
                occurredAt, 7L, "{\"eventId\":\"event-1\"}");
        when(repository.findTop50ByPublishedAtIsNullOrderByOccurredAtAsc()).thenReturn(List.of(entity));

        assertEquals(List.of(new PendingEmployeeEvent("event-1", EmployeeCreatedEvent.TYPE, 1,
                occurredAt, 7L, "{\"eventId\":\"event-1\"}")), adapter.findPending());
    }

    @Test
    void marksExistingEventAsPublished() {
        var entity = new EmployeeEventOutboxJpaEntity("event-1", EmployeeCreatedEvent.TYPE, 1,
                Instant.EPOCH, 7L, "{}");
        when(repository.findById("event-1")).thenReturn(Optional.of(entity));

        adapter.markPublished("event-1");

        org.junit.jupiter.api.Assertions.assertNotNull(entity.getPublishedAt());
    }

    @Test
    void ignoresMissingEventWhenMarkingPublished() {
        when(repository.findById("missing")).thenReturn(Optional.empty());

        adapter.markPublished("missing");

        verify(repository).findById("missing");
    }
}
