package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.Contato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContatoJpaRepository extends JpaRepository<Contato, UUID> {

    @Query("SELECT c FROM Contato c WHERE c.usuario.id = :usuarioId ORDER BY c.nome ASC")
    List<Contato> listarPorUsuario(@Param("usuarioId") UUID usuarioId);

    @Query("SELECT c FROM Contato c WHERE c.usuario.id = :usuarioId AND c.chavePix = :chavePix")
    Optional<Contato> buscarPorUsuarioEChavePix(@Param("usuarioId") UUID usuarioId, @Param("chavePix") String chavePix);
}
