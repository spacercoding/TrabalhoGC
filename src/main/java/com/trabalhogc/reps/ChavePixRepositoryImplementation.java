package com.trabalhogc.reps;

import com.trabalhogc.model.ChavePix;
import com.trabalhogc.model.ReciboPix;
import java.util.HashMap;
import java.util.Map;

public class ChavePixRepositoryImplementation implements ChavePixRepository {
    private Map<String, ReciboPix> recibosPix = new HashMap<>();
    private Map<String, ChavePix> chavesPix = new HashMap<>();

    @Override
    public ChavePix salvar(ChavePix chavePix) {
        if (chavePix != null && chavePix.getValor() != null) {
            chavesPix.put(chavePix.getValor(), chavePix);
        }
        return chavePix;
    }

    @Override
    public ChavePix buscarPorValor(String valor) {
        return chavesPix.get(valor);
    }

    @Override
    public void deletarPorValor(String valor) {
        chavesPix.remove(valor);
    }

    @Override
    public ReciboPix salvar(ReciboPix chavePix) {
        recibosPix.put(chavePix.getChave(), chavePix);
        return chavePix;
    }

    @Override
    public ReciboPix buscarPorChave(String chave) {
        ReciboPix chavePix = recibosPix.get(chave);
        if (chavePix == null) {
            throw new IllegalArgumentException("Chave pix inexistente");
        }
        return chavePix;
    }
}