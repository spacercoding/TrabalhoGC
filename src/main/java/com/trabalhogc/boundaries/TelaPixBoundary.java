package com.trabalhogc.boundaries;

import com.trabalhogc.controllers.PixControl;
import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.ContaBancariaRepositoryInMemory;
import java.util.List;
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
            if (contaLogada != null) {
                System.out.println("Sua conta: " + contaLogada.getNumero() + " | Saldo: R$ " + contaLogada.getSaldo());
            }
            System.out.println("1: Fazer uma transferência.");
            System.out.println("2: Solicitar dados de transferência.");
            System.out.println("3: Exibir histórico.");
            System.out.println("0: Voltar ao menu principal.");
            System.out.print("Opção: ");
            
            String opcao = scanner.nextLine();
            
            if (opcao.equals("0")) {
                break;
            } else if (opcao.equals("1")) {
                realizarTransferencia();
            } else if (opcao.equals("2")) {
                solicitarDadosTransferencia();
            } else if (opcao.equals("3")) {
                if (controlador != null) {
                    exibirHistorico(controlador.listarTodasTransacoes());
                }
            } else {
                System.out.println("Opção inválida.");
            }
        }
    }

    public void solicitarDadosTransferencia() {
        System.out.println("\n=== SOLICITAR DADOS DE TRANSFERÊNCIA ===");
        System.out.print("Informe a chave Pix destino: ");
        String chave = scanner.nextLine().trim();

        System.out.print("Informe o valor (R$): ");
        String valorStr = scanner.nextLine().trim();

        try {
            double valor = Double.parseDouble(valorStr);
            if (controlador != null && contaLogada != null) {
                TransacaoPix t = controlador.iniciarTransferencia(contaLogada, chave, valor);
                System.out.println("Transferência iniciada com ID: " + t.getId());
            }
        } catch (NumberFormatException e) {
            System.out.println("Erro: Valor inválido.");
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void exibirHistorico(List<TransacaoPix> transacoes) {
        System.out.println("\n=== HISTÓRICO DE TRANSAÇÕES PIX ===");
        if (transacoes == null || transacoes.isEmpty()) {
            System.out.println("Nenhuma transação registrada.");
            return;
        }
        for (TransacaoPix t : transacoes) {
            System.out.printf("ID: %s | Data: %s | Valor: R$ %.2f | Status: %s%n",
                    t.getId(),
                    t.getDataHora(),
                    t.getValor(),
                    t.getStatus());
        }
    }
    
    private void realizarTransferencia() {
        try {
            System.out.print("Informe a chave Pix do destinatário: ");
            String chave = scanner.nextLine().trim();

            System.out.print("Informe o valor da transferência: ");
            double valor = Double.parseDouble(scanner.nextLine().trim());

            ContaBancaria contaDestino = repositorio != null ? repositorio.buscaPorChave(chave) : null;

            if (contaDestino == null) {
                System.out.println("Erro: Nenhuma conta encontrada com esta chave Pix.");
                return;
            }

            controlador.transferirValor(contaLogada, contaDestino, valor);
            System.out.println("\nTransferência realizada com sucesso!");
            System.out.println("Seu novo saldo é: R$ " + contaLogada.getSaldo());
            
        } catch (NumberFormatException e) {
            System.out.println("Erro: Formato de valor numérico inválido.");
        } catch (Exception e) {
            System.out.println("Erro ao transferir: " + e.getMessage());
        }
    }
}