package com.trabalhogc.boundaries;

import com.trabalhogc.controllers.ControleUsuario;
import com.trabalhogc.model.Usuario;

import java.util.Scanner;
import java.util.UUID;

public class TelaUsuarioBoundary {

    private final ControleUsuario usuarioControl;
    private final Scanner scanner;

    public TelaUsuarioBoundary(ControleUsuario usuarioControl) {
        this.usuarioControl = usuarioControl;
        this.scanner = new Scanner(System.in);
    }

    public void exibirFormularioCadastro() {
        System.out.println("=== CADASTRO DE USUÁRIO ===");

        System.out.print("Nome: ");
        String nome = scanner.nextLine();

        System.out.print("Documento (CPF/CNPJ): ");
        String documento = scanner.nextLine();

        System.out.print("E-mail: ");
        String email = scanner.nextLine();

        System.out.print("Telefone: ");
        String telefone = scanner.nextLine();

        try {
            Usuario usuarioCriado = usuarioControl.cadastrar(nome, documento, email, telefone);
            System.out.println("\nUsuário cadastrado com sucesso!");
            System.out.println("ID gerado: " + usuarioCriado.getId());
        } catch (Exception e) {
            System.err.println("\nErro ao cadastrar usuário: " + e.getMessage());
        }
    }

    public void capturarDadosAtualizacao() {
        System.out.println("=== ATUALIZAÇÃO DE USUÁRIO ===");

        System.out.print("Informe o ID do usuário (UUID): ");
        String idStr = scanner.nextLine();

        try {
            UUID id = UUID.fromString(idStr);

            System.out.print("Novo Nome: ");
            String nome = scanner.nextLine();

            System.out.print("Novo Documento: ");
            String documento = scanner.nextLine();

            System.out.print("Novo E-mail: ");
            String email = scanner.nextLine();

            System.out.print("Novo Telefone: ");
            String telefone = scanner.nextLine();

            Usuario usuarioAtualizado = usuarioControl.atualizarUsuario(id, nome, documento, email, telefone);

            if (usuarioAtualizado != null) {
                System.out.println("\nUsuário atualizado com sucesso!");
            } else {
                System.out.println("\nUsuário não encontrado.");
            }
        } catch (IllegalArgumentException e) {
            System.err.println("\nErro de formato ou validação: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("\nErro ao atualizar usuário: " + e.getMessage());
        }
    }
}