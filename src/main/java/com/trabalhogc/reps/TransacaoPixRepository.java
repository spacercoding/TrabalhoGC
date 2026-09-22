package com.trabalhogc.reps;

import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TransacaoPix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransacaoPixRepository extends JpaRepository<TransacaoPix, UUID> {

    @Query("SELECT t FROM TransacaoPix t WHERE t.origem.id = :contaId OR t.destino.id = :contaId")
    List<TransacaoPix> findByContaId(@Param("contaId") UUID contaId);

    @Query("SELECT t FROM TransacaoPix t WHERE (t.origem.usuario.id = :usuarioId) OR (t.destino.usuario.id = :usuarioId)")
    List<TransacaoPix> findByUsuarioId(@Param("usuarioId") UUID usuarioId);

    List<TransacaoPix> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);

    List<TransacaoPix> findByStatus(StatusTransacao status);

    default TransacaoPix salvar(TransacaoPix transacao) {
        return save(transacao);
    }

    default TransacaoPix buscarPorId(UUID id) {
        if (id == null) {
            return null;
        }
        return findById(id).orElse(null);
    }

    default List<TransacaoPix> buscarPorConta(UUID contaId) {
        if (contaId == null) {
            return Collections.emptyList();
        }
        return findByContaId(contaId);
    }

    default List<TransacaoPix> buscarPorUsuario(UUID usuarioId) {
        if (usuarioId == null) {
            return Collections.emptyList();
        }
        return findByUsuarioId(usuarioId);
    }

    default List<TransacaoPix> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            return Collections.emptyList();
        }
        return findByDataHoraBetween(inicio, fim);
    }

    default List<TransacaoPix> buscarPorStatus(StatusTransacao status) {
        if (status == null) {
            return Collections.emptyList();
        }
        return findByStatus(status);
    }
}
