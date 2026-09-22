package com.trabalhogc.boundaries;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class NotificacaoBoundary {

    public static class NotificacaoItem {
        private String mensagem;
        private LocalDateTime dataHora;

        public NotificacaoItem(String mensagem) {
            this.mensagem = mensagem;
            this.dataHora = LocalDateTime.now();
        }

        public String getMensagem() {
            return mensagem;
        }

        public LocalDateTime getDataHora() {
            return dataHora;
        }
    }

    private final List<NotificacaoItem> historicoNotificacoes = new ArrayList<>();

    public void exibirNotificacaoApp(String mensagem) {
        System.out.println("[NOTIFICAÇÃO APP] " + mensagem);
        historicoNotificacoes.add(new NotificacaoItem(mensagem));
    }

    public List<NotificacaoItem> getHistoricoNotificacoes() {
        return new ArrayList<>(historicoNotificacoes);
    }
}
