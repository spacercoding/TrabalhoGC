package com.trabalhogc.rest;

import com.trabalhogc.boundaries.NotificacaoBoundary;
import com.trabalhogc.boundaries.NotificacaoBoundary.NotificacaoItem;
import com.trabalhogc.controllers.NotificacaoControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestParam;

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
    public ResponseEntity<List<NotificacaoItem>> listar(@RequestParam(required = false) UUID usuarioId) {
        List<NotificacaoItem> notificacoes = notificacaoBoundary.getHistoricoNotificacoes();
        if (usuarioId != null) {
            notificacoes = notificacoes.stream()
                .filter(item -> usuarioId.equals(item.getUsuarioId()))
                .toList();
        }
        return ResponseEntity.ok(notificacoes);
    }

    @PostMapping
    public ResponseEntity<?> enviarPush(@RequestBody Map<String, String> payload) {
        String mensagem = payload.get("mensagem");
        notificacaoBoundary.exibirNotificacaoApp(mensagem);
        return ResponseEntity.ok(Map.of("sucesso", true));
    }

    @PostMapping("/simular")
    public ResponseEntity<?> simularEnvio(@RequestBody Map<String, String> payload) {
        try {
            NotificacaoItem notificacao = notificacaoControl.simularEnvio(
                payload.get("canal"),
                payload.get("destinatario"),
                payload.get("mensagem"));
            return ResponseEntity.ok(notificacao);
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("erro", exception.getMessage()));
        }
    }
}
