import java.util.HashMap;
import java.util.Map;

public class ChavePixRepositoryImplementation implements ChavePixRepository {
    private Map<String, Pix> chavesPix = new HashMap<>();

    @Override
    public Pix salvar(Pix chavePix) {
        chavesPix.put(chavePix.getChave(), chavePix);

        return chavePix;
    }
    
    @Override
    public Pix buscarPorChave(String chave) {
        Pix chavePix = chavesPix.get(chave);

        if (chavePix == null) {
            // Tratamento de erro
        } 

        return chavePix;
    }
}