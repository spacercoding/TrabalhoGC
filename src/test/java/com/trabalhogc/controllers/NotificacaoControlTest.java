package com.trabalhogc.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.trabalhogc.boundaries.NotificacaoBoundary;
import com.trabalhogc.model.CanalNotificacao;
import org.junit.jupiter.api.Test;

class NotificacaoControlTest {

    @Test
    void deveRegistrarNotificacaoPorEmail() {
        NotificacaoBoundary boundary = new NotificacaoBoundary();
        NotificacaoControl control = new NotificacaoControl(boundary);

        control.enviar(CanalNotificacao.EMAIL, "aluno@exemplo.com", "Pagamento aprovado");

        var notificacao = boundary.getHistoricoNotificacoes().get(0);
        assertEquals("EMAIL", notificacao.getCanal());
        assertEquals("aluno@exemplo.com", notificacao.getDestinatario());
        assertEquals("Pagamento aprovado", notificacao.getMensagem());
    }

    @Test
    void deveRegistrarNotificacaoPorSms() {
        NotificacaoBoundary boundary = new NotificacaoBoundary();
        NotificacaoControl control = new NotificacaoControl(boundary);

        control.enviar(CanalNotificacao.SMS, "11999999999", "Pagamento aprovado");

        assertEquals("SMS", boundary.getHistoricoNotificacoes().get(0).getCanal());
    }

    @Test
    void deveRecusarMensagemVazia() {
        NotificacaoBoundary boundary = new NotificacaoBoundary();

        assertThrows(IllegalArgumentException.class,
                () -> boundary.enviar(CanalNotificacao.EMAIL, "aluno@exemplo.com", ""));
    }
}
