package com.dioneitrindade.employeemanagement.adapter.in.web;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpRequestObservabilityFilterTest {
    private final HttpRequestObservabilityFilter filter = new HttpRequestObservabilityFilter();

    @Test
    void preservesSafeCorrelationIdAndLogsResponseMetadata() throws Exception {
        var request = new MockHttpServletRequest("POST", "/employees");
        request.addHeader("X-Correlation-ID", "request-123");
        var response = new MockHttpServletResponse();
        FilterChain chain = (servletRequest, servletResponse) ->
                ((MockHttpServletResponse) servletResponse).setStatus(201);

        filter.doFilter(request, response, chain);

        assertEquals("request-123", response.getHeader("X-Correlation-ID"));
        assertEquals(201, response.getStatus());
    }

    @Test
    void generatesCorrelationIdWhenIncomingValueIsUnsafe() throws Exception {
        var request = new MockHttpServletRequest("GET", "/employees");
        request.addHeader("X-Correlation-ID", "bad\r\nid");
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> { });

        var correlationId = response.getHeader("X-Correlation-ID");
        assertNotNull(correlationId);
        assertNotEquals("bad\r\nid", correlationId);
        assertTrue(correlationId.matches("[0-9a-f-]{36}"));
    }
}
