package com.trabalhogc.controllers;

import com.trabalhogc.reps.UsuarioRepository;
import com.trabalhogc.model.Usuario;
import java.util.UUID;

public class ControleUsuario {

    private final UsuarioRepository usuarioRepositorio;

    public ControleUsuario(UsuarioRepository usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    public Usuario cadastrar(String nome, String documento, String email, String telefone) {

        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }

        if (documento == null || documento.length() != 11) {
            throw new IllegalArgumentException("Documento inválido");
        }

        if (usuarioRepositorio.buscarPorDocumento(documento) != null) {
            throw new IllegalArgumentException("Usuário ja cadastrado");
        }

        Usuario novoUsuario = new Usuario(nome, documento, email, telefone);
        usuarioRepositorio.salvar(novoUsuario);

        System.out.println(novoUsuario.getNome() + " cadastrado com sucesso");
        return novoUsuario;
    }

    public boolean removerUsuario(UUID id) {
        usuarioRepositorio.deletar(id);
        return true;
    }

    public Usuario atualizarUsuario(UUID id, String nome, String documento, String email, String telefone) {
        Usuario usuario = usuarioRepositorio.buscarPorId(id);

        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não encontrado");
        }

        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode ser vazio");
        }

        // Atualizando os dados do usuário encontrado
        usuario.setNome(nome);
        usuario.setDocumento(documento); 
        usuario.setEmail(email);
        usuario.setTelefone(telefone);

        usuarioRepositorio.salvar(usuario);

        System.out.println("Usuário atualizado com sucesso");
        return usuario;
    }
}