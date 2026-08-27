import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class UsuarioRepositoryInMemory implements UsuarioRepository {
    private final Map<UUID, Usuario> bancoEmMemoria = new HashMap<>();

    @Override
    public Usuario salvar(Usuario usuario) {
        bancoEmMemoria.put(usuario.getId(), usuario);
        return usuario;
    }

    @Override
    public Usuario buscarPorId(UUID id) {
        return bancoEmMemoria.get(id);
    }

    @Override
    public void deletar(UUID id) {
        bancoEmMemoria.remove(id);
    }
}

