package com.trabalhogc.reps;

import com.trabalhogc.model.ContaBancaria;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ContaBancariaRepositoryInMemory implements ContaBancariaRepository {
    private Map<UUID, ContaBancaria> repositorioDeContas = new HashMap<>();

    @Override
    public ContaBancaria salvar(ContaBancaria conta) {
        repositorioDeContas.put(conta.getId(), conta);
        return conta;
    }

    @Override
    public ContaBancaria buscarPorId(UUID id) {
        ContaBancaria conta = repositorioDeContas.get(id);
        if (conta == null) {
            throw new IllegalArgumentException("COnta bancária inexistente");
        }

        return conta;
    }
    
    @Override
    public void deletar(UUID id) {
        buscarPorId(id);

        repositorioDeContas.remove(id);
    }
}