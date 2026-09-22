package com.trabalhogc.controllers;

import com.trabalhogc.boundaries.NotificacaoBoundary;
import com.trabalhogc.model.TransacaoPix;
import java.util.UUID;

public class NotificacaoControl {

    private NotificacaoBoundary notificacaoBoundary;

    public NotificacaoControl() {
        this.notificacaoBoundary = new NotificacaoBoundary();
    }

    public NotificacaoControl(NotificacaoBoundary notificacaoBoundary) {
        this.notificacaoBoundary = notificacaoBoundary;
    }

    public void notificarUsuarioSobreTransacao(UUID usuarioId, TransacaoPix transacao) {
        // TODO: A ser implementado pelo colega (Funcionalidade: Notificar Usuário sobre Transações)
        // Deve formatar a mensagem da notificação e delegar para notificacaoBoundary.exibirNotificacaoApp(mensagem)
    }

    public NotificacaoBoundary getNotificacaoBoundary() {
        return notificacaoBoundary;
    }

    public void setNotificacaoBoundary(NotificacaoBoundary notificacaoBoundary) {
        this.notificacaoBoundary = notificacaoBoundary;
    }
}
