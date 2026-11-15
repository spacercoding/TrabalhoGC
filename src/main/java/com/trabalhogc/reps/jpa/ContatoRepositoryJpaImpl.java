package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.Contato;
import com.trabalhogc.reps.ContatoRepository;

import java.util.List;
import java.util.UUID;

public class ContatoRepositoryJpaImpl implements ContatoRepository {

    private final ContatoJpaRepository jpaRepository;

    public ContatoRepositoryJpaImpl(ContatoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Contato salvar(Contato contato) {
        if (contato == null) {
            throw new IllegalArgumentException("Contato não pode ser nulo.");
        }
        return jpaRepository.save(contato);
    }

    @Override
    public Contato buscarPorId(UUID id) {
        if (id == null) {
            return null;
        }
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public List<Contato> listarPorUsuario(UUID usuarioId) {
        if (usuarioId == null) {
            return List.of();
        }
        return jpaRepository.listarPorUsuario(usuarioId);
    }

    @Override
    public Contato buscarPorUsuarioEChave(UUID usuarioId, String chavePix) {
        if (usuarioId == null || chavePix == null) {
            return null;
        }
        return jpaRepository.buscarPorUsuarioEChavePix(usuarioId, chavePix.trim()).orElse(null);
    }

    @Override
    public void deletar(UUID id) {
        if (id != null) {
            jpaRepository.deleteById(id);
        }
    }
}
