package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.ContaBancaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContaBancariaJpaRepository extends JpaRepository<ContaBancaria, UUID> {
    Optional<ContaBancaria> findByChavePix(String chavePix);
    Optional<ContaBancaria> findByNumero(String numero);

    @Query("SELECT DISTINCT c FROM ContaBancaria c LEFT JOIN c.chavesPix k WHERE c.chavePix = :chave OR k.valor = :chave")
    List<ContaBancaria> buscarPorQualquerChave(@Param("chave") String chave);
}
