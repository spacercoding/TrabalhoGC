package ControleUsuario;


import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ControleUsuario {
    private List<Usuario> usuariosCadastrados;

    public ControleUsuario() {
        this.usuariosCadastrados = new ArrayList<>();
    }

    public Usuario cadastrar(String nome, String cpf, String email, String telefone) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }
        if (cpf == null || cpf.length() != 11) {
            throw new IllegalArgumentException("Cpf inválido");
        }
        for (Usuario usuario : usuariosCadastrados) {
            if (usuario.getCpf().equals(cpf)) {
                throw new IllegalArgumentException("Cpf já cadastrado!");
            }
        }
        Usuario novoUsuario = new Usuario(nome, cpf, email, telefone);
        usuariosCadastrados.add(novoUsuario);
        System.out.println(novoUsuario.getNome() + "cadastrado com sucesso");
        return novoUsuario;
    }

    public List<Usuario> getUsuariosCadastrados() {
        return usuariosCadastrados;
    }

    public boolean removerUsuario(UUID id) {
        for (Usuario usuario : usuariosCadastrados) {
            if (usuario.getId().equals(id)) {
                usuariosCadastrados.remove(usuario);
                return true;
            }
        }
        throw new IllegalArgumentException("Usuário não encontrado");
    }

    public Usuario atualizarUsuario(UUID id, String nome, String email, String telefone) {
        for (Usuario usuario : usuariosCadastrados) {
            if (usuario.getId().equals(id)) {
                if (nome == null || nome.trim().isEmpty()) {
                    throw new IllegalArgumentException("O nome não pode ser vazio.");
                }
                usuario.setNome(nome);
                usuario.setEmail(email);
                usuario.setTelefone(telefone);

                System.out.println("Dados do usuário atualizados com sucesso!");
                return usuario;
            }
        }
        throw new IllegalArgumentException("Usuário não encontrado para o ID informado.");
    }
}

