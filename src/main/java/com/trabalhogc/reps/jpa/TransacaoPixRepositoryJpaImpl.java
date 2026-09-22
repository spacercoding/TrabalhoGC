package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.TransacaoPixRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TransacaoPixRepositoryJpaImpl implements TransacaoPixRepository {

    private final TransacaoPixJpaRepository jpaRepository;

    public TransacaoPixRepositoryJpaImpl(TransacaoPixJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public TransacaoPix salvar(TransacaoPix transacao) {
        if (transacao == null) {
            throw new IllegalArgumentException("Transação não pode ser nula.");
        }
        return jpaRepository.save(transacao);
    }

    @Override
    public TransacaoPix buscarPorId(UUID id) {
        if (id == null) {
            return null;
        }
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public List<TransacaoPix> buscarPorConta(UUID contaId) {
        if (contaId == null) {
            return new ArrayList<>();
        }
        return jpaRepository.buscarPorConta(contaId);
    }

    @Override
    public List<TransacaoPix> buscarPorUsuario(UUID usuarioId) {
        if (usuarioId == null) {
            return new ArrayList<>();
        }
        return jpaRepository.buscarPorUsuario(usuarioId);
    }

    @Override
    public List<TransacaoPix> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            return new ArrayList<>();
        }
        return jpaRepository.findByDataHoraBetween(inicio, fim);
    }

    @Override
    public List<TransacaoPix> buscarPorStatus(StatusTransacao status) {
        if (status == null) {
            return new ArrayList<>();
        }
        return jpaRepository.findByStatus(status);
    }
}
