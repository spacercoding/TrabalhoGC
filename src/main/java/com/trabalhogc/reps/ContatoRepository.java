package com.trabalhogc.reps;

import com.trabalhogc.model.Contato;
import java.util.List;
import java.util.UUID;

public interface ContatoRepository {
    Contato salvar(Contato contato);
    Contato buscarPorId(UUID id);
    List<Contato> listarPorUsuario(UUID usuarioId);
    Contato buscarPorUsuarioEChave(UUID usuarioId, String chavePix);
    void deletar(UUID id);
}
