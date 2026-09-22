package com.trabalhogc.reps;

import com.trabalhogc.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByDocumento(String documento);

    default Usuario buscarPorDocumento(String documento) {
        return findByDocumento(documento).orElse(null);
    }

    default Usuario buscarPorId(UUID id) {
        return findById(id).orElse(null);
    }

    default Usuario salvar(Usuario usuario) {
        return save(usuario);
    }

    default void deletar(UUID id) {
        deleteById(id);
    }

    default List<Usuario> listarTodos() {
        return findAll();
    }
}