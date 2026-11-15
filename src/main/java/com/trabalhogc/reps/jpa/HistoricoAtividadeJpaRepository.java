package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.RegistroAtividade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HistoricoAtividadeJpaRepository extends JpaRepository<RegistroAtividade, UUID> {
    List<RegistroAtividade> findByUsuarioIdOrderByDataHoraDesc(UUID usuarioId);
}