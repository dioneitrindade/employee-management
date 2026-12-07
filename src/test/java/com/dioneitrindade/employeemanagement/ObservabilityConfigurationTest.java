package com.dioneitrindade.employeemanagement;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObservabilityConfigurationTest {
    @Test
    void exposesPrometheusAndTracingConfiguration() throws IOException {
        var properties = new Properties();
        try (var input = new ClassPathResource("application.properties").getInputStream()) {
            properties.load(input);
        }

        assertTrue(properties.getProperty("management.endpoints.web.exposure.include")
                .contains("prometheus"));
        assertTrue(properties.getProperty("spring.kafka.template.observation-enabled").equals("true"));
        assertTrue(properties.getProperty("spring.kafka.listener.observation-enabled").equals("true"));
        assertEquals("logstash", properties.getProperty("logging.structured.format.console"));
        assertTrue(properties.containsKey("management.tracing.sampling.probability"));
        assertTrue(properties.containsKey("management.otlp.tracing.endpoint"));
    }
}
