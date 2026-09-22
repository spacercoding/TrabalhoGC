package com.trabalhogc.reps;

import com.trabalhogc.model.ContaBancaria;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ContaBancariaRepositoryInMemory implements ContaBancariaRepository {
    private Map<UUID, ContaBancaria> repositorioDeContas = new HashMap<>();

    public ContaBancaria buscaPorChave(String chave) {

        for (UUID id : repositorioDeContas.keySet()) {

            if (repositorioDeContas.get(id).getChavePix().equals(chave)) {

                return repositorioDeContas.get(id);

            }

        }

        return null;
    }

    @Override
    public ContaBancaria salvar(ContaBancaria conta) {
        if (conta.getId() == null) {
            conta.setId(UUID.randomUUID());
        }
        repositorioDeContas.put(conta.getId(), conta);
        return conta;
    }

    @Override
    public ContaBancaria buscarPorId(UUID id) {
        ContaBancaria conta = repositorioDeContas.get(id);
        if (conta == null) {
            throw new IllegalArgumentException("Conta bancária inexistente");
        }

        return conta;
    }
    
    @Override
    public void deletar(UUID id) {
        buscarPorId(id);

        repositorioDeContas.remove(id);
    }

    public java.util.List<ContaBancaria> listarTodas() {
        return new java.util.ArrayList<>(repositorioDeContas.values());
    }
}