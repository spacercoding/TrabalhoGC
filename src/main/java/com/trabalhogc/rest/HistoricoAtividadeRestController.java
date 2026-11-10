package com.trabalhogc.rest;

import com.trabalhogc.controllers.HistoricoAtividadeControl;
import com.trabalhogc.model.RegistroAtividade;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/historico")
@CrossOrigin(origins = "*")
public class HistoricoAtividadeRestController {

    private final HistoricoAtividadeControl historicoControl;

    public HistoricoAtividadeRestController(HistoricoAtividadeControl historicoControl) {
        this.historicoControl = historicoControl;
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<RegistroAtividade>> consultarPorUsuario(@PathVariable UUID usuarioId) {
        return ResponseEntity.ok(historicoControl.consultar(usuarioId));
    }
}