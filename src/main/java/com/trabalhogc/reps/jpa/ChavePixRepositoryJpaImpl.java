package com.trabalhogc.reps.jpa;

import com.trabalhogc.model.ChavePix;
import com.trabalhogc.model.ReciboPix;
import com.trabalhogc.reps.ChavePixRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

public class ChavePixRepositoryJpaImpl implements ChavePixRepository {

    private final ChavePixJpaRepository jpaRepository;
    private final Map<String, ReciboPix> recibosPix = new HashMap<>();

    public ChavePixRepositoryJpaImpl(ChavePixJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ChavePix salvar(ChavePix chavePix) {
        if (chavePix == null || chavePix.getValor() == null) {
            return chavePix;
        }
        return jpaRepository.save(chavePix);
    }

    @Override
    public ChavePix buscarPorValor(String valor) {
        if (valor == null) {
            return null;
        }
        return jpaRepository.findByValorComConta(valor.trim()).orElse(null);
    }

    @Override
    @Transactional
    public void deletarPorValor(String valor) {
        if (valor != null) {
            jpaRepository.deletarDiretoPorValor(valor.trim());
        }
    }

    @Override
    public ReciboPix salvar(ReciboPix chavePix) {
        if (chavePix != null && chavePix.getChave() != null) {
            recibosPix.put(chavePix.getChave(), chavePix);
        }
        return chavePix;
    }

    @Override
    public ReciboPix buscarPorChave(String chave) {
        ReciboPix recibo = recibosPix.get(chave);
        if (recibo == null) {
            throw new IllegalArgumentException("Chave pix inexistente");
        }
        return recibo;
    }
}
