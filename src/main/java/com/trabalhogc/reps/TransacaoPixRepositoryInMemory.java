package com.trabalhogc.reps;

import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TransacaoPix;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class TransacaoPixRepositoryInMemory implements TransacaoPixRepository {
    private final Map<UUID, TransacaoPix> transacoes = new HashMap<>();

    @Override
    public TransacaoPix salvar(TransacaoPix transacao) {
        if (transacao == null) {
            throw new IllegalArgumentException("Transação não pode ser nula.");
        }
        if (transacao.getId() == null) {
            transacao.setId(UUID.randomUUID());
        }
        transacoes.put(transacao.getId(), transacao);
        return transacao;
    }

    @Override
    public TransacaoPix buscarPorId(UUID id) {
        return transacoes.get(id);
    }

    @Override
    public List<TransacaoPix> buscarPorConta(UUID contaId) {
        if (contaId == null) {
            return new ArrayList<>();
        }
        return transacoes.values().stream()
                .filter(t -> (t.getOrigem() != null && contaId.equals(t.getOrigem().getId())) ||
                        (t.getDestino() != null && contaId.equals(t.getDestino().getId())))
                .collect(Collectors.toList());
    }

    @Override
    public List<TransacaoPix> buscarPorUsuario(UUID usuarioId) {
        if (usuarioId == null) {
            return new ArrayList<>();
        }
        return transacoes.values().stream()
                .filter(t -> (t.getOrigem() != null && usuarioId.equals(t.getOrigem().getUsuarioId())) ||
                        (t.getDestino() != null && usuarioId.equals(t.getDestino().getUsuarioId())))
                .collect(Collectors.toList());
    }

    @Override
    public List<TransacaoPix> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            return new ArrayList<>();
        }

        return transacoes.values().stream()
                .filter(t -> t.getDataHora() != null &&
                        !t.getDataHora().isBefore(inicio) &&
                        !t.getDataHora().isAfter(fim))
                .collect(Collectors.toList());
    }

    @Override
    public List<TransacaoPix> buscarPorStatus(StatusTransacao status) {
        if (status == null) {
            return new ArrayList<>();
        }
        return transacoes.values().stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }
}
