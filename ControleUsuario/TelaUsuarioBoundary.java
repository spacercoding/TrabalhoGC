package ControleUsuario;

import java.util.Scanner;

public class TelaUsuarioBoundary {
    private final ControleUsuario controleUsuario;
    private final Scanner scanner;

    public TelaUsuarioBoundary(ControleUsuario controleUsuario) {
        this.controleUsuario = controleUsuario;
        this.scanner = new Scanner(System.in);
    }

    public void exibirFormularioCadastro() {
        System.out.println("\n=== CADASTRO DE USUÁRIO ===");
        try {
            System.out.print("Informe o nome: ");
            String nome = scanner.nextLine();

            System.out.print("Informe o documento: ");
            String documento = scanner.nextLine();

            System.out.print("Informe o email: ");
            String email = scanner.nextLine();

            System.out.print("Informe o telefone: ");
            String telefone = scanner.nextLine();

            Usuario usuario = controleUsuario.cadastrar(nome, documento, email, telefone);
            System.out.println("Usuário cadastrado com sucesso!");
            System.out.println("ID: " + usuario.getId());
            System.out.println("Nome: " + usuario.getNome());
            System.out.println("Documento: " + usuario.getDocumento());
            System.out.println("Email: " + usuario.getEmail());
            System.out.println("Telefone: " + usuario.getTelefone());

        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao cadastrar usuário: " + e.getMessage());
        }
    }

    public void capturarDadosAtualizacao() {
        System.out.println("\n=== ATUALIZAÇÃO DE USUÁRIO ===");
        try {
            System.out.print("Informe o documento do usuário: ");
            String documento = scanner.nextLine();

            System.out.print("Informe o novo nome: ");
            String nome = scanner.nextLine();

            System.out.print("Informe o novo email: ");
            String email = scanner.nextLine();

            System.out.print("Informe o novo telefone: ");
            String telefone = scanner.nextLine();

            Usuario usuarioAtualizado = controleUsuario.atualizarUsuario(documento, nome, email, telefone);
            System.out.println("Usuário atualizado com sucesso!");
            System.out.println("Nome: " + usuarioAtualizado.getNome());
            System.out.println("Email: " + usuarioAtualizado.getEmail());
            System.out.println("Telefone: " + usuarioAtualizado.getTelefone());

        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao atualizar usuário: " + e.getMessage());
        }
    }
}
