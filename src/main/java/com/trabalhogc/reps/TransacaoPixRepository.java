package com.trabalhogc.reps;

import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TransacaoPix;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface TransacaoPixRepository {
    TransacaoPix salvar(TransacaoPix transacao);
    TransacaoPix buscarPorId(UUID id);
    List<TransacaoPix> buscarPorConta(UUID contaId);
    List<TransacaoPix> buscarPorUsuario(UUID usuarioId);
    List<TransacaoPix> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim);
    List<TransacaoPix> buscarPorStatus(StatusTransacao status);
}
