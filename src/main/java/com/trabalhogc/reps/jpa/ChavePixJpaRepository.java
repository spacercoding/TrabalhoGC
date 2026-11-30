package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.ChavePix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface ChavePixJpaRepository extends JpaRepository<ChavePix, String> {
    Optional<ChavePix> findByValor(String valor);

    @Query("SELECT c FROM ChavePix c LEFT JOIN FETCH c.contaBancaria WHERE c.valor = :valor")
    Optional<ChavePix> findByValorComConta(@Param("valor") String valor);

    @Modifying
    @Transactional
    @Query("DELETE FROM ChavePix c WHERE c.valor = :valor")
    void deletarDiretoPorValor(@Param("valor") String valor);
}
