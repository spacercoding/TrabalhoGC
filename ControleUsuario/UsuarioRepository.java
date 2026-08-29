package ControleUsuario;

import java.util.UUID;
// criando a interface
public interface UsuarioRepository {
    Usuario salvar(Usuario usuario);
    Usuario buscarPorId(UUID id);
    void deletar(UUID id);
}
