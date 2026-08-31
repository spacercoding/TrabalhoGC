package com.trabalhogc.boundaries;

import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.controllers.ContaBancariaControl;
import java.util.Scanner;
import java.util.UUID;

public class TelaContaBoundary {
    private final ContaBancariaControl contaControl;
    private final Scanner scanner;

    public TelaContaBoundary(ContaBancariaControl contaControl) {
        this.contaControl = contaControl;
        this.scanner = new Scanner(System.in);
    }

    public void exibirFormularioConta() {
        System.out.println("\n=== CADASTRO DE CONTA BANCÁRIA ===");
        try {
            System.out.print("Informe o ID do Usuário (UUID): ");
            UUID usuarioId = UUID.fromString(scanner.nextLine());

            System.out.print("Informe a Agência: ");
            String agencia = scanner.nextLine();

            System.out.print("Informe o Número da Conta: ");
            String numero = scanner.nextLine();

            System.out.print("Informe a Chave Pix da Conta: ");
            String chavePix = scanner.nextLine();

            ContaBancaria contaCriada = contaControl.criarContaBancaria(usuarioId, agencia, numero, chavePix);
            System.out.println("Conta criada com sucesso!");
            System.out.println("ID da Conta: " + contaCriada.getId());
            System.out.println("Agência: " + contaCriada.getAgencia() + " | Número: " + contaCriada.getNumero() + " | Chave Pix: " + contaCriada.getChavePix());

        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao criar conta: " + e.getMessage());
        }
    }

        public void solicitarRemocaoConta() {
        System.out.println("\n=== REMOÇÃO DE CONTA BANCÁRIA ===");
        try {
            System.out.print("Informe o ID da Conta a ser removida: ");
            UUID contaId = UUID.fromString(scanner.nextLine());

            boolean removido = contaControl.removerContaBancaria(contaId);
            if (removido) {
                System.out.println("Conta removida com sucesso!");
            } else {
                System.out.println("Conta não encontrada.");
            }
        } catch (Exception e) {
            System.out.println("Erro ao remover conta: " + e.getMessage());
        }
    }


}
