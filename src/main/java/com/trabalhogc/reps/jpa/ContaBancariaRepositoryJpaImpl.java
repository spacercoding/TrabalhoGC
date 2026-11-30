package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.reps.ContaBancariaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class ContaBancariaRepositoryJpaImpl implements ContaBancariaRepository {

    private final ContaBancariaJpaRepository jpaRepository;

    public ContaBancariaRepositoryJpaImpl(ContaBancariaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ContaBancaria salvar(ContaBancaria conta) {
        if (conta == null) {
            throw new IllegalArgumentException("Conta não pode ser nula.");
        }
        return jpaRepository.save(conta);
    }

    @Override
    public ContaBancaria buscarPorId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Conta bancária inexistente");
        }
        return jpaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Conta bancária inexistente"));
    }

    @Override
    public void deletar(UUID id) {
        buscarPorId(id);
        jpaRepository.deleteById(id);
    }

    @Override
    public List<ContaBancaria> listarTodas() {
        return jpaRepository.findAll();
    }

    @Override
    public ContaBancaria buscaPorChave(String chave) {
        if (chave == null || chave.isBlank()) {
            return null;
        }
        String chaveLimpa = chave.trim();
        List<ContaBancaria> contas = jpaRepository.buscarPorQualquerChave(chaveLimpa);
        if (!contas.isEmpty()) {
            return contas.get(0);
        }
        return jpaRepository.findByChavePix(chaveLimpa).orElse(null);
    }

    @Override
    @Transactional
    public void limparChavePix(String valor) {
        if (valor != null && !valor.isBlank()) {
            jpaRepository.limparChavePixPorValor(valor.trim());
        }
    }
}
