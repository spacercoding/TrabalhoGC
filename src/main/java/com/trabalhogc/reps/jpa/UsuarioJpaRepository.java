package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioJpaRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByDocumento(String documento);
    Optional<Usuario> findByEmailIgnoreCase(String email);
}
