package com.trabalhogc.observability;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.HandlerMapping;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CorrelationAndMetricsFilterTest {

    @Test
    void usaPadraoDaRotaQuandoDisponivel() {
        MockHttpServletRequest request = new MockHttpServletRequest(
                "GET", "/api/historico/usuario/123");
        request.setAttribute(
                HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE,
                "/api/historico/usuario/{usuarioId}");

        assertEquals(
                "/api/historico/usuario/{usuarioId}",
                CorrelationAndMetricsFilter.normalizeRoute(request));
    }

    @Test
    void substituiUuidNumericoNoFallback() {
        MockHttpServletRequest request = new MockHttpServletRequest(
                "GET",
                "/api/historico/usuario/58994a55-f089-4bb9-4bb2-955b3806079c");

        assertEquals(
                "/api/historico/usuario/{id}",
                CorrelationAndMetricsFilter.normalizeRoute(request));
    }
}
