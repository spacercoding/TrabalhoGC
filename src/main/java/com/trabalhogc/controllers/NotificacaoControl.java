package com.trabalhogc.controllers;

import com.trabalhogc.boundaries.NotificacaoBoundary;
import com.trabalhogc.model.CanalNotificacao;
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
        String mensagem = String.format("Usuário %s: Transação de R$ %.2f com status %s.", 
            usuarioId,
            transacao != null ? transacao.getValor() : 0.0,
            transacao != null ? transacao.getStatus() : "DESCONHECIDO");

        if (notificacaoBoundary != null) {
            notificacaoBoundary.exibirNotificacaoApp(mensagem);
        }
    }

    public void enviar(CanalNotificacao canal, String destinatario, String mensagem) {
        notificacaoBoundary.enviar(canal, destinatario, mensagem);
    }

    public NotificacaoBoundary getNotificacaoBoundary() {
        return notificacaoBoundary;
    }

    public void setNotificacaoBoundary(NotificacaoBoundary notificacaoBoundary) {
        this.notificacaoBoundary = notificacaoBoundary;
    }
}
