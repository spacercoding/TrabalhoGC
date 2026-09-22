package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.ChavePix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChavePixJpaRepository extends JpaRepository<ChavePix, String> {
    Optional<ChavePix> findByValor(String valor);
}
