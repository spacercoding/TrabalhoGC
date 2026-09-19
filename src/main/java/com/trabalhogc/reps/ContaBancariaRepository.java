package com.trabalhogc.reps;

import com.trabalhogc.model.ContaBancaria;
import java.util.UUID;

public interface ContaBancariaRepository {
    ContaBancaria salvar(ContaBancaria conta);
    ContaBancaria buscarPorId(UUID id);
    void deletar(UUID id);
}
