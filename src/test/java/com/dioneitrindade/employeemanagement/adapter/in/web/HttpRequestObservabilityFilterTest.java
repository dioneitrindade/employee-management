package com.dioneitrindade.employeemanagement.adapter.in.web;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpRequestObservabilityFilterTest {
    private final HttpRequestObservabilityFilter filter = new HttpRequestObservabilityFilter();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void preservesSafeCorrelationIdAndResponseStatus() throws Exception {
        var request = new MockHttpServletRequest("POST", "/employees");
        request.addHeader("X-Correlation-ID", "request-123");
        var response = new MockHttpServletResponse();
        FilterChain chain = (servletRequest, servletResponse) ->
                ((MockHttpServletResponse) servletResponse).setStatus(201);

        filter.doFilter(request, response, chain);

        assertEquals("request-123", response.getHeader("X-Correlation-ID"));
        assertEquals(201, response.getStatus());
        assertNull(MDC.get("correlationId"));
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

    @Test
    void rejectsOverlongCorrelationId() throws Exception {
        var request = new MockHttpServletRequest("GET", "/employees");
        request.addHeader("X-Correlation-ID", "a".repeat(65));
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> { });

        assertNotEquals("a".repeat(65), response.getHeader("X-Correlation-ID"));
        assertTrue(response.getHeader("X-Correlation-ID").matches("[0-9a-f-]{36}"));
    }

    @Test
    void clearsCorrelationIdFromMdcOnRuntimeException() {
        var request = new MockHttpServletRequest("GET", "/employees");
        var response = new MockHttpServletResponse();

        try {
            filter.doFilter(request, response, (servletRequest, servletResponse) -> {
                throw new IllegalStateException("failure");
            });
        } catch (Exception exception) {
            assertTrue(exception instanceof IllegalStateException);
        }

        assertFalse(MDC.getCopyOfContextMap() != null && MDC.getCopyOfContextMap().containsKey("correlationId"));
    }
}
