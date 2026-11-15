package com.trabalhogc.controllers;

import com.trabalhogc.model.Contato;
import com.trabalhogc.model.TipoChavePix;
import com.trabalhogc.model.Usuario;
import com.trabalhogc.reps.ContatoRepository;
import com.trabalhogc.reps.UsuarioRepository;
import java.util.List;
import java.util.UUID;

public class ContatoControl {

    private final ContatoRepository contatoRepository;
    private final UsuarioRepository usuarioRepository;

    public ContatoControl(ContatoRepository contatoRepository, UsuarioRepository usuarioRepository) {
        if (contatoRepository == null) {
            throw new IllegalArgumentException("Repositório de contatos não pode ser nulo.");
        }
        if (usuarioRepository == null) {
            throw new IllegalArgumentException("Repositório de usuários não pode ser nulo.");
        }
        this.contatoRepository = contatoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Contato adicionarContato(UUID usuarioId, String nome, String chavePix, TipoChavePix tipo) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("ID do usuário é obrigatório.");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do contato não pode ser vazio.");
        }
        if (chavePix == null || chavePix.trim().isEmpty()) {
            throw new IllegalArgumentException("Chave Pix do contato não pode ser vazia.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo da chave Pix é obrigatório.");
        }

        Usuario usuario = usuarioRepository.buscarPorId(usuarioId);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não encontrado.");
        }

        String chaveNormalizada = chavePix.trim();
        Contato contatoExistente = contatoRepository.buscarPorUsuarioEChave(usuarioId, chaveNormalizada);
        if (contatoExistente != null) {
            throw new IllegalArgumentException("Você já possui um contato salvo com esta chave Pix.");
        }

        Contato novoContato = new Contato(usuario, nome.trim(), chaveNormalizada, tipo);
        return contatoRepository.salvar(novoContato);
    }

    public List<Contato> listarContatosDoUsuario(UUID usuarioId) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("ID do usuário é obrigatório.");
        }
        return contatoRepository.listarPorUsuario(usuarioId);
    }

    public boolean removerContato(UUID usuarioId, UUID contatoId) {
        if (usuarioId == null || contatoId == null) {
            throw new IllegalArgumentException("IDs de usuário e contato são obrigatórios.");
        }

        Contato contato = contatoRepository.buscarPorId(contatoId);
        if (contato == null) {
            return false;
        }

        if (!usuarioId.equals(contato.getUsuarioId())) {
            throw new IllegalArgumentException("Contato não pertence a este usuário.");
        }

        contatoRepository.deletar(contatoId);
        return true;
    }
}
