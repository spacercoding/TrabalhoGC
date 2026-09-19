package com.trabalhogc.reps;

import com.trabalhogc.model.ReciboPix;

public interface ChavePixRepository {
    ReciboPix salvar(ReciboPix chavePix);
    
    ReciboPix buscarPorChave(String chave);
}