package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.Usuario;
import com.trabalhogc.reps.UsuarioRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class UsuarioRepositoryJpaImpl implements UsuarioRepository {

    private final UsuarioJpaRepository jpaRepository;

    public UsuarioRepositoryJpaImpl(UsuarioJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo.");
        }
        return jpaRepository.save(usuario);
    }

    @Override
    public Usuario buscarPorId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Id não encontrado");
        }
        return jpaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Id não encontrado"));
    }

    @Override
    public Usuario buscarPorDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            return null;
        }
        return jpaRepository.findByDocumento(documento).orElse(null);
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return jpaRepository.findByEmailIgnoreCase(email).orElse(null);
    }

    @Override
    @Transactional
    public void deletar(UUID id) {
        buscarPorId(id);
        jpaRepository.deletarTransacoesPorUsuarioId(id);
        jpaRepository.deletarChavesPixPorUsuarioId(id);
        jpaRepository.deletarContatosPorUsuarioId(id);
        jpaRepository.deletarHistoricoPorUsuarioId(id);
        jpaRepository.deletarContasPorUsuarioId(id);
        jpaRepository.deleteById(id);
    }

    @Override
    public List<Usuario> listarTodos() {
        return jpaRepository.findAll();
    }
}
