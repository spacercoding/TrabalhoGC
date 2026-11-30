package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioJpaRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByDocumento(String documento);
    Optional<Usuario> findByEmailIgnoreCase(String email);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM tb_transacao_pix WHERE conta_origem_id IN (SELECT id FROM tb_conta_bancaria WHERE usuario_id = :usuarioId) OR conta_destino_id IN (SELECT id FROM tb_conta_bancaria WHERE usuario_id = :usuarioId)", nativeQuery = true)
    void deletarTransacoesPorUsuarioId(@Param("usuarioId") UUID usuarioId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM tb_chave_pix WHERE conta_id IN (SELECT id FROM tb_conta_bancaria WHERE usuario_id = :usuarioId)", nativeQuery = true)
    void deletarChavesPixPorUsuarioId(@Param("usuarioId") UUID usuarioId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM tb_contato WHERE usuario_id = :usuarioId", nativeQuery = true)
    void deletarContatosPorUsuarioId(@Param("usuarioId") UUID usuarioId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM tb_historico_atividade WHERE usuario_id = :usuarioId", nativeQuery = true)
    void deletarHistoricoPorUsuarioId(@Param("usuarioId") UUID usuarioId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM tb_conta_bancaria WHERE usuario_id = :usuarioId", nativeQuery = true)
    void deletarContasPorUsuarioId(@Param("usuarioId") UUID usuarioId);
}

