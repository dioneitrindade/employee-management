package com.dioneitrindade.employeemanagement.adapter.in.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class HttpRequestObservabilityFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(HttpRequestObservabilityFilter.class);
    private static final String CORRELATION_HEADER = "X-Correlation-ID";
    private static final Pattern SAFE_CORRELATION_ID = Pattern.compile("[A-Za-z0-9._-]{1,64}");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        var suppliedId = request.getHeader(CORRELATION_HEADER);
        var correlationId = suppliedId != null && SAFE_CORRELATION_ID.matcher(suppliedId).matches()
                ? suppliedId : UUID.randomUUID().toString();
        var started = System.nanoTime();
        MDC.put("correlationId", correlationId);
        response.setHeader(CORRELATION_HEADER, correlationId);

        log.atInfo()
                .addKeyValue("event", "http.request.started")
                .addKeyValue("correlationId", correlationId)
                .addKeyValue("http.method", request.getMethod())
                .addKeyValue("http.path", request.getRequestURI())
                .log("HTTP request received");

        var outcome = "success";
        try {
            filterChain.doFilter(request, response);
        } catch (ServletException | IOException | RuntimeException exception) {
            outcome = "error";
            throw exception;
        } finally {
            log.atInfo()
                    .addKeyValue("event", "http.request.completed")
                    .addKeyValue("correlationId", correlationId)
                    .addKeyValue("http.method", request.getMethod())
                    .addKeyValue("http.path", request.getRequestURI())
                    .addKeyValue("http.status_code", response.getStatus())
                    .addKeyValue("duration_ms", (System.nanoTime() - started) / 1_000_000)
                    .addKeyValue("outcome", outcome)
                    .log("HTTP response completed");
            MDC.remove("correlationId");
        }
    }
}
