package com.trabalhogc.rest;

import com.trabalhogc.boundaries.NotificacaoBoundary;
import com.trabalhogc.boundaries.NotificacaoBoundary.NotificacaoItem;
import com.trabalhogc.controllers.NotificacaoControl;
import com.trabalhogc.model.CanalNotificacao;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notificacoes")
@CrossOrigin(origins = "*")
public class NotificacaoRestController {

    private final NotificacaoBoundary notificacaoBoundary;
    private final NotificacaoControl notificacaoControl;

    public NotificacaoRestController(NotificacaoBoundary notificacaoBoundary, NotificacaoControl notificacaoControl) {
        this.notificacaoBoundary = notificacaoBoundary;
        this.notificacaoControl = notificacaoControl;
    }

    @GetMapping
    public ResponseEntity<List<NotificacaoItem>> listar() {
        return ResponseEntity.ok(notificacaoBoundary.getHistoricoNotificacoes());
    }

    @PostMapping
    public ResponseEntity<?> enviarPush(@RequestBody Map<String, String> payload) {
        try {
            String mensagem = payload.get("mensagem");
            String destinatario = payload.get("destinatario");
            String canalInformado = payload.get("canal");
            if (canalInformado == null) {
                throw new IllegalArgumentException("Informe o canal SMS ou EMAIL.");
            }
            CanalNotificacao canal = CanalNotificacao.valueOf(canalInformado.trim().toUpperCase());

            notificacaoControl.enviar(canal, destinatario, mensagem);
            return ResponseEntity.ok(Map.of("sucesso", true, "canal", canal.name()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }
}
