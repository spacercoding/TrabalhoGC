package com.trabalhogc.reps;

import com.trabalhogc.model.Usuario;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
//implementando a interface
public class UsuarioRepositoryInMemory implements UsuarioRepository {
    private Map<UUID, Usuario> repositorioDeDados = new HashMap<>();

    @Override
    public Usuario salvar(Usuario usuario){
        if (usuario.getId() == null) {
            usuario.setId(UUID.randomUUID());
        }
        repositorioDeDados.put(usuario.getId(), usuario);
        return usuario;
    }

    @Override
    public Usuario buscarPorId(UUID id){
        Usuario usuario = repositorioDeDados.get(id);
        if (usuario == null){
            throw new IllegalArgumentException("Id não encontrado");
        } 
        return usuario;
    }

    @Override
    public Usuario buscarPorDocumento(String documento){
        for(Usuario usuario : repositorioDeDados.values()){
            if (usuario.getDocumento().equals(documento)){
                return usuario;
            }
        }
        return null;
    }

    @Override
    public void deletar(UUID id){
        buscarPorId(id);
        repositorioDeDados.remove(id);
    }

    @Override
    public java.util.List<Usuario> listarTodos() {
        return new java.util.ArrayList<>(repositorioDeDados.values());
    }
}

