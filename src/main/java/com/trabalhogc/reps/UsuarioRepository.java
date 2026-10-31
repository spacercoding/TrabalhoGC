package com.trabalhogc.reps;

import com.trabalhogc.model.Usuario;
import java.util.UUID;
// criando a interface
public interface UsuarioRepository {
    Usuario salvar(Usuario usuario);
    Usuario buscarPorId(UUID id);
    Usuario buscarPorDocumento(String documento);
    default Usuario buscarPorEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return listarTodos().stream()
                .filter(usuario -> email.equalsIgnoreCase(usuario.getEmail()))
                .findFirst()
                .orElse(null);
    }
    void deletar(UUID id);
    default java.util.List<Usuario> listarTodos() { return java.util.Collections.emptyList(); }
}