package com.trabalhogc.rest;

import com.trabalhogc.controllers.PixControl;
import com.trabalhogc.controllers.HistoricoAtividadeControl;
import com.trabalhogc.model.ChavePix;
import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.TipoChavePix;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.ChavePixRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/pix")
@CrossOrigin(origins = "*")
public class PixRestController {

    private final PixControl pixControl;
    private final ContaBancariaRepository contaRepository;
    private final ChavePixRepository chaveRepository;
    private final HistoricoAtividadeControl historicoControl;

    @Autowired
    public PixRestController(PixControl pixControl, ContaBancariaRepository contaRepository,
            ChavePixRepository chaveRepository, HistoricoAtividadeControl historicoControl) {
        this.pixControl = pixControl;
        this.contaRepository = contaRepository;
        this.chaveRepository = chaveRepository;
        this.historicoControl = historicoControl;
    }

    public PixRestController(PixControl pixControl, ContaBancariaRepository contaRepository,
            ChavePixRepository chaveRepository) {
        this(pixControl, contaRepository, chaveRepository, null);
    }

    @PostMapping("/chaves/gerar-aleatoria")
    public ResponseEntity<?> gerarChaveAleatoria() {
        String chave = pixControl.gerarChaveAleatoria();
        return ResponseEntity.ok(Map.of("chave", chave));
    }

    @PostMapping("/chaves")
    public ResponseEntity<?> associarChave(@RequestBody Map<String, String> payload) {
        try {
            String valor = payload.get("valor");
            String tipoStr = payload.get("tipo");
            UUID contaId = UUID.fromString(payload.get("contaId"));

            TipoChavePix tipo = TipoChavePix.valueOf(tipoStr.toUpperCase().trim());
            ChavePix chave = pixControl.associarChave(valor, tipo, contaId);
            return ResponseEntity.ok(chave);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @DeleteMapping("/chaves/{valor}")
    public ResponseEntity<?> removerChave(@PathVariable String valor) {
        try {
            ChavePix chave = chaveRepository.buscarPorValor(valor);
            if (chave == null) {
                // Tenta buscar via campo chave_pix da conta diretamente
                List<ContaBancaria> contas = contaRepository.listarTodas();
                ContaBancaria contaComChave = contas.stream()
                        .filter(c -> valor.equals(c.getChavePix()))
                        .findFirst().orElse(null);
                if (contaComChave == null) {
                    return ResponseEntity.notFound().build();
                }
                contaComChave.setChavePix(null);
                contaRepository.salvar(contaComChave);
                return ResponseEntity.ok(Map.of("sucesso", true));
            }
            // Remove da tabela tb_chave_pix
            chaveRepository.deletarPorValor(valor);
            // Limpa o campo chave_pix da conta bancária associada
            if (chave.getContaBancaria() != null) {
                ContaBancaria conta = chave.getContaBancaria();
                if (valor.equals(conta.getChavePix())) {
                    conta.setChavePix(null);
                    contaRepository.salvar(conta);
                }
            }
            return ResponseEntity.ok(Map.of("sucesso", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/transferir")
    public ResponseEntity<?> transferir(@RequestBody Map<String, Object> payload) {
        try {
            UUID contaOrigemId = UUID.fromString((String) payload.get("contaOrigemId"));
            String chaveDestino = (String) payload.get("chaveDestino");
            Double valor = Double.valueOf(payload.get("valor").toString());

            ContaBancaria origem = contaRepository.buscarPorId(contaOrigemId);
            if (origem == null) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Conta de origem não encontrada"));
            }

            Double latitude = payload.get("latitude") != null ? Double.valueOf(payload.get("latitude").toString()) : null;
            Double longitude = payload.get("longitude") != null ? Double.valueOf(payload.get("longitude").toString()) : null;
            String cidade = payload.get("cidade") != null ? payload.get("cidade").toString() : null;
            String estado = payload.get("estado") != null ? payload.get("estado").toString() : null;

            TransacaoPix transacao = pixControl.iniciarTransferencia(origem, chaveDestino, valor, latitude, longitude, cidade, estado);
                registrarAtividade(origem.getUsuarioId(), "PIX_INICIADO",
                    String.format(java.util.Locale.forLanguageTag("pt-BR"), "Transferência Pix de R$ %.2f iniciada.", valor));
            return ResponseEntity.ok(transacao);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/agendar")
    public ResponseEntity<?> agendar(@RequestBody Map<String, Object> payload) {
        try {
            UUID contaOrigemId = UUID.fromString((String) payload.get("contaOrigemId"));
            String chaveDestino = (String) payload.get("chaveDestino");
            Double valor = Double.valueOf(payload.get("valor").toString());
            LocalDateTime dataAgendamento = LocalDateTime.parse((String) payload.get("dataAgendamento"));

            Double latitude = payload.get("latitude") != null ? Double.valueOf(payload.get("latitude").toString()) : null;
            Double longitude = payload.get("longitude") != null ? Double.valueOf(payload.get("longitude").toString()) : null;
            String cidade = payload.get("cidade") != null ? payload.get("cidade").toString() : null;
            String estado = payload.get("estado") != null ? payload.get("estado").toString() : null;

            ContaBancaria origem = contaRepository.buscarPorId(contaOrigemId);
            if (origem == null) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Conta de origem não encontrada"));
            }

            TransacaoPix transacao = pixControl.agendarTransferencia(
                    origem, chaveDestino, valor, dataAgendamento, latitude, longitude, cidade, estado);
            registrarAtividade(origem.getUsuarioId(), "PIX_AGENDADO",
                    String.format(java.util.Locale.forLanguageTag("pt-BR"),
                            "Pix de R$ %.2f agendado para %s.", valor, dataAgendamento));
            return ResponseEntity.ok(transacao);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/transacoes")
    public ResponseEntity<List<TransacaoPix>> listarTransacoes() {
        return ResponseEntity.ok(pixControl.listarTodasTransacoes());
    }

    @GetMapping("/transacoes/filtrar")
    public ResponseEntity<List<TransacaoPix>> filtrarTransacoes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(pixControl.filtrarTransacoesPorData(inicio, fim));
    }

    @PostMapping("/transacoes/{id}/executar")
    public ResponseEntity<?> executar(@PathVariable UUID id) {
        try {
            TransacaoPix transacao = pixControl.buscarTransacaoPorId(id);
            boolean sucesso = pixControl.executarTransacaoPix(id);
            if (sucesso) {
                if (transacao != null) {
                    registrarAtividade(transacao.getOrigem().getUsuarioId(), "PIX_CONCLUIDO",
                            "Transferência Pix concluída com sucesso.");
                    if (!transacao.getOrigem().getUsuarioId().equals(transacao.getDestino().getUsuarioId())) {
                        registrarAtividade(transacao.getDestino().getUsuarioId(), "PIX_RECEBIDO",
                                "Pix recebido com sucesso.");
                    }
                }
                return ResponseEntity.ok(Map.of("sucesso", true, "mensagem", "Transação executada com sucesso"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("sucesso", false, "erro", "Não foi possível executar a transação (verifique saldo, status ou data agendada)"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/transacoes/{id}/cancelar")
    public ResponseEntity<?> cancelar(@PathVariable UUID id) {
        try {
            TransacaoPix transacao = pixControl.buscarTransacaoPorId(id);
            boolean sucesso = pixControl.cancelarTransacaoPendente(id);
            if (sucesso) {
                if (transacao != null) {
                    registrarAtividade(transacao.getOrigem().getUsuarioId(), "PIX_CANCELADO",
                            "Transferência Pix pendente cancelada.");
                }
                return ResponseEntity.ok(Map.of("sucesso", true, "mensagem", "Transação cancelada com sucesso"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("sucesso", false, "erro", "Transação não pode ser cancelada (não está pendente ou não existe)"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    private void registrarAtividade(UUID usuarioId, String tipo, String descricao) {
        if (historicoControl != null) {
            historicoControl.registrar(usuarioId, tipo, descricao);
        }
    }
    @PostMapping("/transacoes/{id}/estornar")
    public ResponseEntity<?> estornar(@PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> payload, HttpSession session) {
        try {
            UUID usuarioSolicitanteId = (UUID) session.getAttribute("usuarioAutenticadoId");
            if (usuarioSolicitanteId == null) {
                return ResponseEntity.status(401).body(Map.of("sucesso", false,
                        "erro", "Faça login para solicitar o estorno."));
            }
            String motivo = payload != null ? payload.get("motivo") : null;
            boolean sucesso = pixControl.estornarTransacaoPix(id, motivo, usuarioSolicitanteId);
            if (sucesso) {
                return ResponseEntity.ok(Map.of("sucesso", true, "mensagem", "Transação estornada com sucesso. Saldo restituído."));
            } else {
                return ResponseEntity.badRequest().body(Map.of("sucesso", false, "erro", "Não foi possível estornar a transação."));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("sucesso", false, "erro",
                    e.getMessage() != null ? e.getMessage() : "Dados inválidos para o estorno."));
        }
    }
}
