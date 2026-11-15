package com.trabalhogc.reps;

import com.trabalhogc.model.ChavePix;
import com.trabalhogc.model.ReciboPix;

public interface ChavePixRepository {
    ChavePix salvar(ChavePix chavePix);
    
    ChavePix buscarPorValor(String valor);

    void deletarPorValor(String valor);

    ReciboPix salvar(ReciboPix chavePix);

    ReciboPix buscarPorChave(String chave);
}