package com.trabalhogc.controllers;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class PixAgendadoScheduler {

    private static final Logger logger = LoggerFactory.getLogger(PixAgendadoScheduler.class);

    private final PixControl pixControl;

    public PixAgendadoScheduler(PixControl pixControl) {
        this.pixControl = pixControl;
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void executarPixAgendados() {
        try {
            pixControl.executarAgendamentosPendentes();
        } catch (RuntimeException e) {
            logger.error("Falha ao processar Pix agendados; a execução será tentada novamente.", e);
        }
    }
}