import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class UsuarioRepositoryImplementation implements UsuarioRepository {
    private Map<UUID, Usuario> repositorioDeUsuarios = new HashMap<>();

    @Override
    public Usuario salvar(Usuario usuario) {
        buscarPorId(usuario.getId());

        repositorioDeUsuarios.put(usuario.getId(), usuario);
    }

    @Override
    public Usuario buscarPorId(UUID id) {
        Usuario usuario = repositorioDeUsuarios.get(id);
        if (usuario == null) {
            // Tratamento de erro
        }

        return usuario;
    }
    
    @Override
    public void deletar(UUID id) {
        buscarPorId(id);

        repositorioDeUsuarios.remove(id);
    }
}