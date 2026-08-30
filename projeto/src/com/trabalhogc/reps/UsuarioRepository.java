package com.trabalhogc.reps;

import com.trabalhogc.model.Usuario;
import java.util.UUID;
// criando a interface
public interface UsuarioRepository {
    Usuario salvar(Usuario usuario);
    Usuario buscarPorId(UUID id);
    Usuario buscarPorDocumento(String documento);
    void deletar(UUID id);
}