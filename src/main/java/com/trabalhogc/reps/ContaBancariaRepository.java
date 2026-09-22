package com.trabalhogc.reps;

import com.trabalhogc.model.ContaBancaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContaBancariaRepository extends JpaRepository<ContaBancaria, UUID> {
    Optional<ContaBancaria> findByChavePix(String chavePix);

    default ContaBancaria buscaPorChave(String chave) {
        return findByChavePix(chave).orElse(null);
    }

    default ContaBancaria salvar(ContaBancaria conta) {
        return save(conta);
    }

    default ContaBancaria buscarPorId(UUID id) {
        return findById(id).orElse(null);
    }

    default void deletar(UUID id) {
        deleteById(id);
    }

    default List<ContaBancaria> listarTodas() {
        return findAll();
    }
}
