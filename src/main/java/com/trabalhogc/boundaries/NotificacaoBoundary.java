package com.trabalhogc.boundaries;

import com.trabalhogc.model.CanalNotificacao;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificacaoBoundary {

    public static class NotificacaoItem {
        private String mensagem;
        private LocalDateTime dataHora;
        private String canal;
        private String destinatario;

        public NotificacaoItem(String mensagem) {
            this(mensagem, "APP", null);
        }

        public NotificacaoItem(String mensagem, String canal, String destinatario) {
            this.mensagem = mensagem;
            this.dataHora = LocalDateTime.now();
            this.canal = canal;
            this.destinatario = destinatario;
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
    }

    private final List<NotificacaoItem> historicoNotificacoes = new ArrayList<>();

    public void exibirNotificacaoApp(String mensagem) {
        System.out.println("[NOTIFICAÇÃO APP] " + mensagem);
        historicoNotificacoes.add(new NotificacaoItem(mensagem));
    }

    public void enviar(CanalNotificacao canal, String destinatario, String mensagem) {
        if (canal == null) {
            throw new IllegalArgumentException("O canal deve ser SMS ou EMAIL.");
        }
        if (destinatario == null || destinatario.trim().isEmpty()) {
            throw new IllegalArgumentException("O destinatário não pode ser vazio.");
        }
        if (mensagem == null || mensagem.trim().isEmpty()) {
            throw new IllegalArgumentException("A mensagem não pode ser vazia.");
        }

        System.out.printf("[NOTIFICAÇÃO %s] Para: %s - %s%n", canal, destinatario, mensagem);
        historicoNotificacoes.add(new NotificacaoItem(mensagem, canal.name(), destinatario));
    }

    public List<NotificacaoItem> getHistoricoNotificacoes() {
        return new ArrayList<>(historicoNotificacoes);
    }
}
