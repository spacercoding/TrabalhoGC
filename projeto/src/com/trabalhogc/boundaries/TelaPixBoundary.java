package com.trabalhogc.boundaries;

import com.trabalhogc.controllers.PixControl;
import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.reps.ContaBancariaRepositoryInMemory;
import java.util.Scanner;

public class TelaPixBoundary {

    private final PixControl controlador;
    private final Scanner scanner;
    private ContaBancaria contaLogada;
    private final ContaBancariaRepositoryInMemory repositorio;

    public TelaPixBoundary(PixControl controlador, ContaBancariaRepositoryInMemory repositorio) {
        this.controlador = controlador;
        this.repositorio = repositorio;
        this.scanner = new Scanner(System.in);
    }

    public void setConta(ContaBancaria conta) {
        this.contaLogada = conta;
    }

    public void exibirMenuPix() {
        while (true) {
            System.out.println("\n=== MENU PIX ===");
            System.out.println("Sua conta: " + contaLogada.getNumero() + " | Saldo: R$ " + contaLogada.getSaldo());
            System.out.println("1: Fazer uma transferência.");
            System.out.println("0: Voltar ao menu principal.");
            System.out.print("Opção: ");
            
            String opcao = scanner.nextLine();
            
            if (opcao.equals("0")) {
                break;
            } else if (opcao.equals("1")) {
                realizarTransferencia();
            } else {
                System.out.println("Opção inválida.");
            }
        }
    }
    
    private void realizarTransferencia() {
        try {
            System.out.print("Informe a chave Pix do destinatário: ");
            String chave = scanner.nextLine().trim();

            System.out.print("Informe o valor da transferência: ");
            double valor = Double.parseDouble(scanner.nextLine().trim());

            ContaBancaria contaDestino = repositorio.buscaPorChave(chave);

            if (contaDestino == null) {
                System.out.println("Erro: Nenhuma conta encontrada com esta chave Pix.");
                return;
            }

            controlador.transferirValor(contaLogada, contaDestino, valor);
            System.out.println("\n Transferência realizada com sucesso!");
            System.out.println("Seu novo saldo é: R$ " + contaLogada.getSaldo());
            
        } catch (NumberFormatException e) {
            System.out.println("Erro: Formato de valor numérico inválido.");
        } catch (Exception e) {
            System.out.println("Erro ao transferir: " + e.getMessage());
        }
    }
}