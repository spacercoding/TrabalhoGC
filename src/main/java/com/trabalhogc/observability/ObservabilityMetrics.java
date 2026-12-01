package com.trabalhogc.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ObservabilityMetrics {

    @Bean
    public Counter pixAmountCounter(MeterRegistry registry) {
        return Counter.builder("pix_amount_reais_total")
                .description("Volume de PIX simulado em reais")
                .register(registry);
    }

}
