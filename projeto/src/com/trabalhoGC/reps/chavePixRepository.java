public interface ChavePixRepository {
    Pix salvar(Pix chavePix);
    
    Pix buscarPorChave(String chave);
}