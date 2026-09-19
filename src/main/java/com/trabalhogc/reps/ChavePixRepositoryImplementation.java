package com.trabalhogc.reps;

import com.trabalhogc.model.ReciboPix;
import java.util.HashMap;
import java.util.Map;

public class ChavePixRepositoryImplementation implements ChavePixRepository {
    private Map<String, ReciboPix> chavesPix = new HashMap<>();

    @Override
    public ReciboPix salvar(ReciboPix chavePix) {
        chavesPix.put(chavePix.getChave(), chavePix);

        return chavePix;
    }
    
    @Override
    public ReciboPix buscarPorChave(String chave) {
        ReciboPix chavePix = chavesPix.get(chave);

        if (chavePix == null) {
            throw new IllegalArgumentException("Chave pix inexistente");
        } 

        return chavePix;
    }
}