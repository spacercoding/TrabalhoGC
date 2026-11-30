package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.ContaBancaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContaBancariaJpaRepository extends JpaRepository<ContaBancaria, UUID> {
    Optional<ContaBancaria> findByChavePix(String chavePix);
    Optional<ContaBancaria> findByNumero(String numero);

    @Query("SELECT DISTINCT c FROM ContaBancaria c LEFT JOIN c.chavesPix k WHERE c.chavePix = :chave OR k.valor = :chave")
    List<ContaBancaria> buscarPorQualquerChave(@Param("chave") String chave);

    @Modifying
    @Transactional
    @Query("UPDATE ContaBancaria c SET c.chavePix = null WHERE c.chavePix = :valor")
    void limparChavePixPorValor(@Param("valor") String valor);
}
