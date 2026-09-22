package com.trabalhogc.controllers;

import com.trabalhogc.model.Usuario;
import com.trabalhogc.reps.UsuarioRepository;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class ControleUsuario extends UsuarioControl {

    public ControleUsuario(UsuarioRepository usuarioRepositorio) {
        super(usuarioRepositorio);
    }

    public Usuario cadastrar(String nome, String documento, String email, String telefone) {
        return cadastrarUsuario(nome, documento, email, telefone);
    }

    public Usuario atualizarUsuario(UUID id, String nome, String documento, String email, String telefone) {
        Usuario dados = new Usuario(nome, documento, email, telefone);
        dados.setId(id);
        return atualizarDadosUsuario(id, dados);
    }
}