package com.trabalhogc.boundaries;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class NotificacaoBoundary {

    public static class NotificacaoItem {
        private String mensagem;
        private LocalDateTime dataHora;
        private String canal;
        private String destinatario;
        private String status;
        private UUID usuarioId;

        public NotificacaoItem(String mensagem) {
            this(mensagem, "APP", "", "RECEBIDA", null);
        }

        public NotificacaoItem(String mensagem, String canal, String destinatario, String status) {
            this(mensagem, canal, destinatario, status, null);
        }

        public NotificacaoItem(String mensagem, String canal, String destinatario, String status, UUID usuarioId) {
            this.mensagem = mensagem;
            this.dataHora = LocalDateTime.now(ZoneId.of("America/Sao_Paulo"));
            this.canal = canal;
            this.destinatario = destinatario;
            this.status = status;
            this.usuarioId = usuarioId;
        }

        public String getMensagem() {
            return mensagem;
        }

        public LocalDateTime getDataHora() {
            return dataHora;
        }

        public String getCanal() {
            return canal;
        }

        public String getDestinatario() {
            return destinatario;
        }

        public String getStatus() {
            return status;
        }

        public UUID getUsuarioId() {
            return usuarioId;
        }
    }

    private final List<NotificacaoItem> historicoNotificacoes = new ArrayList<>();

    public void exibirNotificacaoApp(String mensagem) {
        exibirNotificacaoApp(mensagem, null);
    }

    public void exibirNotificacaoApp(String mensagem, UUID usuarioId) {
        System.out.println("[NOTIFICAÇÃO APP] " + mensagem);
        historicoNotificacoes.add(new NotificacaoItem(mensagem, "APP", "", "RECEBIDA", usuarioId));
    }

    public NotificacaoItem simularEnvio(String canal, String destinatario, String mensagem) {
        String canalNormalizado = canal == null ? "" : canal.trim().toUpperCase();
        if (!canalNormalizado.equals("SMS") && !canalNormalizado.equals("EMAIL")) {
            throw new IllegalArgumentException("Canal deve ser SMS ou EMAIL");
        }
        if (destinatario == null || destinatario.isBlank()) {
            throw new IllegalArgumentException("Destinatário é obrigatório");
        }
        if (mensagem == null || mensagem.isBlank()) {
            throw new IllegalArgumentException("Mensagem é obrigatória");
        }

        NotificacaoItem notificacao = new NotificacaoItem(
            mensagem.trim(), canalNormalizado, destinatario.trim(), "SIMULADA", null);
        historicoNotificacoes.add(notificacao);
        System.out.printf("[NOTIFICAÇÃO %s SIMULADA] Para: %s - %s%n",
            canalNormalizado, destinatario.trim(), mensagem.trim());
        return notificacao;
    }

    public List<NotificacaoItem> getHistoricoNotificacoes() {
        return new ArrayList<>(historicoNotificacoes);
    }
}
