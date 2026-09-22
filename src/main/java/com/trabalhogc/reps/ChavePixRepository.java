package com.trabalhogc.reps;

import com.trabalhogc.model.ChavePix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChavePixRepository extends JpaRepository<ChavePix, String> {
    Optional<ChavePix> findByValor(String valor);

    default ChavePix buscarPorValor(String valor) {
        if (valor == null) {
            return null;
        }
        return findById(valor).orElseGet(() -> findByValor(valor).orElse(null));
    }

    default ChavePix salvar(ChavePix chavePix) {
        return save(chavePix);
    }
}