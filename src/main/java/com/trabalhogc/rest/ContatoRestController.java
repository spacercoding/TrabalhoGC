package com.trabalhogc.rest;

import com.trabalhogc.controllers.ContatoControl;
import com.trabalhogc.model.Contato;
import com.trabalhogc.model.TipoChavePix;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/contatos")
@CrossOrigin(origins = "*")
public class ContatoRestController {

    private final ContatoControl contatoControl;

    public ContatoRestController(ContatoControl contatoControl) {
        this.contatoControl = contatoControl;
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Contato>> listarPorUsuario(@PathVariable UUID usuarioId) {
        return ResponseEntity.ok(contatoControl.listarContatosDoUsuario(usuarioId));
    }

    @PostMapping
    public ResponseEntity<?> adicionar(@RequestBody Map<String, String> payload) {
        try {
            if (payload.get("usuarioId") == null) {
                return ResponseEntity.badRequest().body(Map.of("erro", "ID do usuário é obrigatório"));
            }
            UUID usuarioId = UUID.fromString(payload.get("usuarioId"));
            String nome = payload.get("nome");
            String chavePix = payload.get("chavePix");
            String tipoStr = payload.get("tipo");

            TipoChavePix tipo = null;
            if (tipoStr != null && !tipoStr.trim().isEmpty()) {
                tipo = TipoChavePix.valueOf(tipoStr.toUpperCase().trim());
            }

            Contato contato = contatoControl.adicionarContato(usuarioId, nome, chavePix, tipo);
            return ResponseEntity.ok(contato);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("erro", "Erro ao salvar contato: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{contatoId}")
    public ResponseEntity<?> remover(@PathVariable UUID contatoId, @RequestParam UUID usuarioId) {
        try {
            boolean removido = contatoControl.removerContato(usuarioId, contatoId);
            if (removido) {
                return ResponseEntity.ok(Map.of("sucesso", true));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }
}
