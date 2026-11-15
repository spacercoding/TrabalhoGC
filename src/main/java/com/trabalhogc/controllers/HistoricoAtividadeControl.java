package com.trabalhogc.controllers;

import com.trabalhogc.model.RegistroAtividade;
import com.trabalhogc.reps.jpa.HistoricoAtividadeJpaRepository;

import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HistoricoAtividadeControl {

    private static final Logger LOGGER = Logger.getLogger(HistoricoAtividadeControl.class.getName());
    private final HistoricoAtividadeJpaRepository repositorio;

    public HistoricoAtividadeControl(HistoricoAtividadeJpaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public void registrar(UUID usuarioId, String tipo, String descricao) {
        if (repositorio == null) {
            return;
        }
        try {
            repositorio.save(new RegistroAtividade(usuarioId, tipo, descricao));
        } catch (RuntimeException e) {
            // Falhas no registro de auditoria não devem interromper operações já existentes.
            LOGGER.log(Level.WARNING, "Não foi possível registrar uma atividade do usuário.", e);
        }
    }

    public List<RegistroAtividade> consultar(UUID usuarioId) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("ID do usuário não pode ser nulo.");
        }
        return repositorio.findByUsuarioIdOrderByDataHoraDesc(usuarioId);
    }
}