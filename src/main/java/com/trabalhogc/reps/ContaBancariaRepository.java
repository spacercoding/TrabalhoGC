package com.trabalhogc.reps;

import com.trabalhogc.model.ContaBancaria;
import java.util.UUID;

public interface ContaBancariaRepository {
    ContaBancaria salvar(ContaBancaria conta);
    ContaBancaria buscarPorId(UUID id);
    void deletar(UUID id);
    default java.util.List<ContaBancaria> listarTodas() { return java.util.Collections.emptyList(); }
    default ContaBancaria buscaPorChave(String chave) { return null; }
    default void limparChavePix(String valor) {}
}
