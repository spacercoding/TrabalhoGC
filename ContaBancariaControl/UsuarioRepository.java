import java.util.UUID;

public interface UsuarioRepository {
    Usuario salvar(Usuario usuario);

    Usuario buscarPorId(UUID id);
    
    void deletar(UUID id);
}
