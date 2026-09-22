package com.trabalhogc.controllers;

import com.trabalhogc.model.Usuario;
import com.trabalhogc.reps.UsuarioRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Primary
public class UsuarioControl {

    private final UsuarioRepository usuarioRepository;

    public UsuarioControl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario cadastrarUsuario(String nome, String documento, String email, String telefone) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }
        if (documento == null || documento.trim().isEmpty()) {
            throw new IllegalArgumentException("Documento não pode ser vazio.");
        }
        if (usuarioRepository != null && usuarioRepository.buscarPorDocumento(documento) != null) {
            throw new IllegalArgumentException("Usuário já cadastrado.");
        }

        Usuario novoUsuario = new Usuario(nome, documento, email, telefone);
        if (usuarioRepository != null) {
            return usuarioRepository.salvar(novoUsuario);
        }
        return novoUsuario;
    }

    public Usuario atualizarDadosUsuario(UUID id, Usuario dados) {
        if (id == null) {
            throw new IllegalArgumentException("ID não pode ser nulo.");
        }
        if (dados == null) {
            throw new IllegalArgumentException("Dados de atualização não podem ser nulos.");
        }

        Usuario usuario = usuarioRepository != null ? usuarioRepository.buscarPorId(id) : null;
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não encontrado.");
        }

        if (dados.getNome() != null) {
            usuario.setNome(dados.getNome());
        }
        if (dados.getDocumento() != null) {
            usuario.setDocumento(dados.getDocumento());
        }
        if (dados.getEmail() != null) {
            usuario.setEmail(dados.getEmail());
        }
        if (dados.getTelefone() != null) {
            usuario.setTelefone(dados.getTelefone());
        }

        if (usuarioRepository != null) {
            return usuarioRepository.salvar(usuario);
        }
        return usuario;
    }

    public boolean removerUsuario(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID não pode ser nulo.");
        }
        if (usuarioRepository != null) {
            usuarioRepository.deletar(id);
            return true;
        }
        return false;
    }
}
