package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.ContaBancaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContaBancariaJpaRepository extends JpaRepository<ContaBancaria, UUID> {
    Optional<ContaBancaria> findByChavePix(String chavePix);
    Optional<ContaBancaria> findByNumero(String numero);
}
