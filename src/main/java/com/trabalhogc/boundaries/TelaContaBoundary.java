package com.trabalhogc.boundaries;

import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.controllers.ContaBancariaControl;
import com.trabalhogc.controllers.PixControl;
import java.util.Scanner;
import java.util.UUID;

public class TelaContaBoundary {
    private final ContaBancariaControl contaControl;
    private final PixControl chavePixControl;
    private final Scanner scanner;

    public TelaContaBoundary(ContaBancariaControl contaControl, PixControl pixControl) {
        this.contaControl = contaControl;
        this.chavePixControl = pixControl;
        this.scanner = new Scanner(System.in);
    }

// Substitua o método exibirMenuConta existente por este:
    public void exibirMenuConta() {
        System.out.println("\n=== GERENCIAMENTO DE CONTA ===");
        System.out.println("1: Cadastrar nova conta");
        System.out.println("2: Remover conta");
        System.out.println("3: Exibir informações da conta"); // NOVA OPÇÃO
        System.out.println("0: Voltar");
        System.out.print("Opção: ");
        
        String op = scanner.nextLine().trim();
        
        if (op.equals("1")) {
            exibirFormularioConta();
        } else if (op.equals("2")) {
            solicitarRemocaoConta();
        } else if (op.equals("3")) {
            exibirInformacoesConta(); // CHAMA O NOVO MÉTODO
        } else if (!op.equals("0")) {
            System.out.println("Opção inválida!");
        }
    }

    // Adicione este NOVO método logo abaixo do exibirMenuConta:
    public void exibirInformacoesConta() {
        System.out.println("\n=== INFORMAÇÕES DA CONTA ===");
        try {
            System.out.print("Informe o ID da Conta (UUID): ");
            String entradaId = scanner.nextLine().trim();
            UUID contaId = UUID.fromString(entradaId);

            // Usa o control para buscar a conta
            ContaBancaria conta = contaControl.buscarContaBancaria(contaId);
            
            System.out.println("\n--- Dados da Conta ---");
            System.out.println("ID da Conta: " + conta.getId());
            System.out.println("Titular (ID do Usuário): " + conta.getUsuarioId());
            System.out.println("Agência: " + conta.getAgencia());
            System.out.println("Número: " + conta.getNumero());
            System.out.println("Chave Pix: " + conta.getChavePix());
            System.out.println("Saldo Atual: R$ " + String.format("%.2f", conta.getSaldo()));
            System.out.println("----------------------\n");

        } catch (IllegalArgumentException e) {
            // Este catch captura tanto UUID mal formatado quanto a exceção de "Conta Inexistente" do Repositório
            System.out.println("Erro: Conta não encontrada ou ID inválido. (" + e.getMessage() + ")");
        } catch (Exception e) {
            System.out.println("Erro inesperado ao buscar conta: " + e.getMessage());
        }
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

            String chavePix = chavePixControl.gerarChaveAleatoria(); 

            ContaBancaria contaCriada = contaControl.criarContaBancaria(usuarioId, agencia, numero, chavePix);
            
            // Adicionando um saldo para testes funcionais do Pix
            contaCriada.creditar(1000.0);
            
            System.out.println("\nConta criada com sucesso!");
            System.out.println("ID da Conta: " + contaCriada.getId());
            System.out.println("Agência: " + contaCriada.getAgencia() + " | Número: " + contaCriada.getNumero());
            System.out.println("Chave Pix gerada: " + contaCriada.getChavePix());
            System.out.println("Saldo bônus inicial para testes: R$ " + contaCriada.getSaldo());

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