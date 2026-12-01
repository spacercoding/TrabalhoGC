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

    @Bean
    public Counter usuariosCadastradosCounter(MeterRegistry registry) {
        return Counter.builder("usuarios_cadastrados_total")
                .description("Total de usuários cadastrados")
                .register(registry);
    }

    @Bean
    public Counter pixEstornadosCounter(MeterRegistry registry) {
        return Counter.builder("pix_estornados_total")
                .description("Total de transações PIX estornadas")
                .register(registry);
    }

    @Bean
    public Counter contasBloqueadasCounter(MeterRegistry registry) {
        return Counter.builder("contas_bloqueadas_total")
                .description("Total de contas bloqueadas por suspeita de fraude")
                .register(registry);
    }

    @Bean
    public Counter chavesPixCadastradasCounter(MeterRegistry registry) {
        return Counter.builder("chaves_pix_cadastradas_total")
                .description("Total de chaves PIX cadastradas")
                .register(registry);
    }

    @Bean
    public Counter pixAgendadosCounter(MeterRegistry registry) {
        return Counter.builder("pix_agendados_total")
                .description("Total de transferências PIX agendadas")
                .register(registry);
    }

}
