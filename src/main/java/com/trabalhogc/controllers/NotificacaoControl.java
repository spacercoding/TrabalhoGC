package com.trabalhogc.controllers;

import com.trabalhogc.boundaries.NotificacaoBoundary;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.model.ContaBancaria;
import java.util.UUID;
import com.trabalhogc.boundaries.NotificacaoBoundary.NotificacaoItem;

public class NotificacaoControl {

    private NotificacaoBoundary notificacaoBoundary;

    public NotificacaoControl() {
        this.notificacaoBoundary = new NotificacaoBoundary();
    }

    public NotificacaoControl(NotificacaoBoundary notificacaoBoundary) {
        this.notificacaoBoundary = notificacaoBoundary;
    }

    public void notificarUsuarioSobreTransacao(UUID usuarioId, TransacaoPix transacao) {
        if (transacao == null) {
            return;
        }

        boolean origem = pertenceAoUsuario(transacao.getOrigem(), usuarioId);
        String mensagem = origem
            ? String.format("Pix enviado de R$ %.2f.", transacao.getValor())
            : String.format("Você recebeu uma transferência de R$ %.2f.",
                transacao.getValor());

        if (notificacaoBoundary != null) {
            notificacaoBoundary.exibirNotificacaoApp(mensagem, usuarioId);
        }
    }

    public void notificarBloqueioPorFraude(UUID usuarioId) {
        if (notificacaoBoundary != null) {
            notificacaoBoundary.exibirNotificacaoApp(
                    "Sua conta foi bloqueada por segurança após a identificação de transações suspeitas. Entre em contato com o suporte",
                    usuarioId);
        }
    }

    private boolean pertenceAoUsuario(ContaBancaria conta, UUID usuarioId) {
        return conta != null && usuarioId != null && usuarioId.equals(conta.getUsuarioId());
    }

    public NotificacaoItem simularEnvio(String canal, String destinatario, String mensagem) {
        return notificacaoBoundary.simularEnvio(canal, destinatario, mensagem);
    }

    public NotificacaoBoundary getNotificacaoBoundary() {
        return notificacaoBoundary;
    }

    public void setNotificacaoBoundary(NotificacaoBoundary notificacaoBoundary) {
        this.notificacaoBoundary = notificacaoBoundary;
    }
}
