package com.dioneitrindade.employeemanagement.adapter.in.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DefaultErrorHandler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;

class EmployeeKafkaConfigurationTest {
    @Test
    void createsConfiguredErrorHandler() {
        var configuration = new EmployeeKafkaErrorHandlingConfiguration();

        CommonErrorHandler handler = configuration.employeeKafkaErrorHandler(mock(KafkaTemplate.class));

        assertInstanceOf(DefaultErrorHandler.class, handler);
    }

    @Test
    void createsMainAndDeadLetterTopicsWithConfiguredNames() {
        var configuration = new EmployeeKafkaTopicConfiguration();
        var createdTopic = configuration.employeeCreatedTopic("employee.created.v1");

        assertEquals("employee.created.v1", createdTopic.name());
        assertEquals("employee.created.v1.DLT",
                configuration.employeeCreatedDeadLetterTopic("employee.created.v1").name());
        assertEquals("employee.status-changed.v1",
                configuration.employeeStatusChangedTopic("employee.status-changed.v1").name());
        assertEquals("employee.status-changed.v1.DLT",
                configuration.employeeStatusChangedDeadLetterTopic("employee.status-changed.v1").name());
        assertEquals(1, createdTopic.numPartitions());
        assertEquals(Short.valueOf((short) 1), createdTopic.replicationFactor());
    }
}
