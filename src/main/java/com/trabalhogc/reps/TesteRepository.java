package com.trabalhogc.reps;

import com.trabalhogc.model.Teste;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TesteRepository extends JpaRepository<Teste, Long> {
}