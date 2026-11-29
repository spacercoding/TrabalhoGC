package com.trabalhogc.rest;

import com.trabalhogc.controllers.RelatorioControl;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/relatorios")
@CrossOrigin(origins = "*")
public class RelatorioRestController {

    private final RelatorioControl relatorioControl;

    public RelatorioRestController(RelatorioControl relatorioControl) {
        this.relatorioControl = relatorioControl;
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> gerarPorUsuario(@PathVariable UUID usuarioId) {
        try {
            String relatorio = relatorioControl.gerarRelatorioPorUsuario(usuarioId);
            return ResponseEntity.ok(Map.of("relatorio", relatorio));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/usuario/{usuarioId}/detalhado")
    public ResponseEntity<?> gerarDetalhadoPorUsuario(
            @PathVariable UUID usuarioId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        try {
            Map<String, Object> resumo = relatorioControl.gerarResumoDetalhadoPorUsuario(usuarioId, inicio, fim);
            return ResponseEntity.ok(resumo);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/periodo")
    public ResponseEntity<?> gerarPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        try {
            String relatorio = relatorioControl.gerarRelatorioPorPeriodo(inicio, fim);
            return ResponseEntity.ok(Map.of("relatorio", relatorio));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }
}
