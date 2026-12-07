package com.dioneitrindade.employeemanagement.adapter.in.messaging;

import com.dioneitrindade.employeemanagement.application.event.EmployeeCreatedEvent;
import com.dioneitrindade.employeemanagement.application.event.EmployeeStatusChangedEvent;
import com.dioneitrindade.employeemanagement.application.model.EmployeeEventHistory;
import com.dioneitrindade.employeemanagement.application.port.out.EmployeeEventHistoryPort;
import com.dioneitrindade.employeemanagement.domain.model.EmployeeStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmployeeEventConsumerTest {
    private EmployeeEventHistoryPort history;
    private EmployeeEventConsumer consumer;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        history = mock(EmployeeEventHistoryPort.class);
        objectMapper = new ObjectMapper().findAndRegisterModules();
        consumer = new EmployeeEventConsumer(objectMapper, history);
    }

    @Test
    void persistsCreatedEventInHistory() throws Exception {
        var event = new EmployeeCreatedEvent("event-1", Instant.parse("2026-01-01T00:00:00Z"), 7L);

        consumer.consumeCreated(objectMapper.writeValueAsString(event));

        verify(history).recordIfAbsent(any(EmployeeEventHistory.class));
    }

    @Test
    void persistsStatusTransitionInHistory() throws Exception {
        var event = new EmployeeStatusChangedEvent("event-2", Instant.parse("2026-01-01T00:00:00Z"),
                7L, EmployeeStatus.ACTIVE, EmployeeStatus.INACTIVE);

        consumer.consumeStatusChanged(objectMapper.writeValueAsString(event));

        verify(history).recordIfAbsent(any(EmployeeEventHistory.class));
    }

    @Test
    void rejectsMalformedCreatedEventWithoutWritingHistory() {
        assertThrows(IllegalStateException.class, () -> consumer.consumeCreated("not-json"));
        verify(history, never()).recordIfAbsent(any(EmployeeEventHistory.class));
    }

    @Test
    void rejectsStatusEventWithoutTransitionStatuses() throws Exception {
        var event = new EmployeeStatusChangedEvent("event-3", EmployeeStatusChangedEvent.TYPE,
                EmployeeStatusChangedEvent.VERSION, Instant.parse("2026-01-01T00:00:00Z"),
                7L, null, null);

        assertThrows(IllegalStateException.class,
                () -> consumer.consumeStatusChanged(objectMapper.writeValueAsString(event)));
        verify(history, never()).recordIfAbsent(any(EmployeeEventHistory.class));
    }

    @Test
    void treatsDuplicateCreatedEventAsIdempotent() throws Exception {
        var event = new EmployeeCreatedEvent("event-4", Instant.parse("2026-01-01T00:00:00Z"), 7L);
        when(history.recordIfAbsent(any(EmployeeEventHistory.class))).thenReturn(false);

        consumer.consumeCreated(objectMapper.writeValueAsString(event));

        verify(history).recordIfAbsent(any(EmployeeEventHistory.class));
    }

    @Test
    void historyFailureIsPropagatedForRetry() throws Exception {
        var event = new EmployeeCreatedEvent("event-5", Instant.parse("2026-01-01T00:00:00Z"), 7L);
        when(history.recordIfAbsent(any(EmployeeEventHistory.class)))
                .thenThrow(new IllegalStateException("database unavailable"));

        assertThrows(IllegalStateException.class,
                () -> consumer.consumeCreated(objectMapper.writeValueAsString(event)));
    }
}
