package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.model.StatusTransacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransacaoPixJpaRepository extends JpaRepository<TransacaoPix, UUID> {

    @Query("SELECT t FROM TransacaoPix t WHERE (t.origem IS NOT NULL AND t.origem.id = :contaId) OR (t.destino IS NOT NULL AND t.destino.id = :contaId)")
    List<TransacaoPix> buscarPorConta(@Param("contaId") UUID contaId);

    @Query("SELECT t FROM TransacaoPix t WHERE (t.origem IS NOT NULL AND (t.origem.usuario.id = :usuarioId OR t.origem.usuarioId = :usuarioId)) OR (t.destino IS NOT NULL AND (t.destino.usuario.id = :usuarioId OR t.destino.usuarioId = :usuarioId))")
    List<TransacaoPix> buscarPorUsuario(@Param("usuarioId") UUID usuarioId);

    List<TransacaoPix> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);

    List<TransacaoPix> findByStatus(StatusTransacao status);
}
