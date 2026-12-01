package com.trabalhogc.rest;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;

import com.trabalhogc.controllers.ContaBancariaControl;
import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.reps.ContaBancariaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/contas")
@CrossOrigin(origins = "*")
public class ContaBancariaRestController {

    private final ContaBancariaControl contaControl;

    @Autowired(required = false)
    private MeterRegistry meterRegistry;
    private final ContaBancariaRepository contaRepository;

    public ContaBancariaRestController(ContaBancariaControl contaControl, ContaBancariaRepository contaRepository) {
        this.contaControl = contaControl;
        this.contaRepository = contaRepository;
    }

    @GetMapping
    public ResponseEntity<List<ContaBancaria>> listar() {
        return ResponseEntity.ok(contaRepository.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable UUID id) {
        try {
            ContaBancaria conta = contaControl.buscarContaBancaria(id);
            if (conta == null) {
                return ResponseEntity.status(404).body(Map.of("erro", "Conta não encontrada"));
            }
            return ResponseEntity.ok(conta);
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/{id}/saldo")
    public ResponseEntity<?> consultarSaldo(@PathVariable UUID id) {
        try {
            Double saldo = contaControl.consultarSaldo(id);
            if (saldo == null) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Funcionalidade pendente de implementação pelo colega (Consultar Saldo)."));
            }
            return ResponseEntity.ok(Map.of("saldo", saldo));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/{id}/depositar")
    public ResponseEntity<?> depositar(@PathVariable UUID id, @RequestBody Map<String, Object> payload) {
        try {
            Double valor = Double.valueOf(payload.get("valor").toString());
            ContaBancaria conta = contaControl.creditar(id, valor);
            return ResponseEntity.ok(conta);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/{id}/sacar")
    public ResponseEntity<?> sacar(@PathVariable UUID id, @RequestBody Map<String, Object> payload) {
        try {
            Double valor = Double.valueOf(payload.get("valor").toString());
            ContaBancaria conta = contaControl.debitar(id, valor);
            return ResponseEntity.ok(conta);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Map<String, String> payload) {
        try {
            UUID usuarioId = UUID.fromString(payload.get("usuarioId"));
            for (ContaBancaria c : contaRepository.listarTodas()) {
                if (c.getUsuarioId() != null && c.getUsuarioId().equals(usuarioId)) {
                    return ResponseEntity.ok(c);
                }
            }

            String agencia = payload.get("agencia");
            String numero = payload.get("numero");
            String chavePix = payload.get("chavePix");

            ContaBancaria nova;
            if (chavePix != null && !chavePix.isBlank()) {
                nova = contaControl.criarContaBancaria(usuarioId, agencia, numero, chavePix);
            } else {
                nova = contaControl.criarContaBancaria(usuarioId, agencia, numero);
            }
            return ResponseEntity.ok(nova);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable UUID id, @RequestBody Map<String, String> payload) {
        try {
            String numero = payload.get("numero");
            String agencia = payload.get("agencia");
            ContaBancaria atualizada = contaControl.atualizarDadosConta(id, numero, agencia);
            return ResponseEntity.ok(atualizada);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/bloquear")
    public ResponseEntity<?> bloquear(@PathVariable UUID id) {
        try {
            boolean bloqueada = contaControl.bloquearContaPorFraude(id);
            if (bloqueada && meterRegistry != null) {
                meterRegistry.counter("contas_bloqueadas_total").increment();
            }
            return ResponseEntity.ok(Map.of("sucesso", bloqueada));
            // if (!bloqueada) {
            //     return ResponseEntity.badRequest().body(Map.of("erro", "Funcionalidade pendente de implementação pelo colega (Bloquear Conta por Fraude).", "sucesso", false));
            // }
            // return ResponseEntity.ok(Map.of("sucesso", true, "mensagem", "Conta bloqueada com sucesso"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> remover(@PathVariable UUID id) {
        try {
            boolean removida = contaControl.removerContaBancaria(id);
            return ResponseEntity.ok(Map.of("sucesso", removida));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }
}
