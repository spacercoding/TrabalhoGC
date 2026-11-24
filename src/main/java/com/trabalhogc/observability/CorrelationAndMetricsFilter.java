package com.trabalhogc.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.concurrent.TimeUnit;

/** Adiciona correlation ID e registra contador, latência e logs para cada requisição. */
@Component
@Order(1)
public class CorrelationAndMetricsFilter extends OncePerRequestFilter {

    private static final Logger LOG = LoggerFactory.getLogger(CorrelationAndMetricsFilter.class);
    private static final String CORRELATION_HEADER = "X-Correlation-ID";
    private static final Pattern UUID_SEGMENT =
            Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");
    private static final Pattern NUMERIC_SEGMENT = Pattern.compile("\\d+");

    private final MeterRegistry registry;
    public CorrelationAndMetricsFilter(MeterRegistry registry) {
        this.registry = registry;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {
        if ("/metrics".equals(request.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }

        String correlationId = request.getHeader(CORRELATION_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        response.setHeader(CORRELATION_HEADER, correlationId);

        long start = System.nanoTime();
        int status = 500;
        try {
            chain.doFilter(request, response);
            status = response.getStatus();
        } finally {
            long elapsed = System.nanoTime() - start;
            String route = normalizeRoute(request);

            Counter.builder("http_requests_total")
                    .tags("method", request.getMethod(),
                            "route", route,
                            "status_code", String.valueOf(status))
                    .register(registry)
                    .increment();
            io.micrometer.core.instrument.Timer.builder("http_request_duration_seconds")
                    .description("Duração das requisições HTTP")
                    .tags("method", request.getMethod(),
                            "route", route,
                            "status_code", String.valueOf(status))
                    .publishPercentileHistogram()
                    .register(registry)
                    .record(elapsed, TimeUnit.NANOSECONDS);

            Map<String, Object> fields = new LinkedHashMap<>();
            fields.put("timestamp", Instant.now().toString());
            fields.put("level", status >= 500 ? "ERROR" : "INFO");
            fields.put("event", "http_request");
            fields.put("correlation_id", correlationId);
            fields.put("method", request.getMethod());
            fields.put("route", route);
            fields.put("status_code", status);
            fields.put("duration_seconds", elapsed / 1_000_000_000.0);
            LOG.info(StructuredLog.asJson(fields));
        }
    }

    static String normalizeRoute(HttpServletRequest request) {
        Object matchingPattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        if (matchingPattern instanceof String pattern && !pattern.isBlank()) {
            return pattern;
        }

        String uri = request.getRequestURI();
        if (uri == null || uri.isBlank()) {
            return "unknown";
        }

        String[] segments = uri.split("/");
        for (int i = 0; i < segments.length; i++) {
            if (UUID_SEGMENT.matcher(segments[i]).matches()
                    || NUMERIC_SEGMENT.matcher(segments[i]).matches()) {
                segments[i] = "{id}";
            }
        }
        String normalized = String.join("/", segments);
        return normalized.startsWith("/") ? normalized : "/" + normalized;
    }
}
