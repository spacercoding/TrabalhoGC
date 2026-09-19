package com.trabalhogc.model;

import java.util.Scanner;
import java.util.UUID;

import com.trabalhogc.boundaries.TelaContaBoundary;
import com.trabalhogc.boundaries.TelaPixBoundary;
import com.trabalhogc.boundaries.TelaUsuarioBoundary;
import com.trabalhogc.controllers.ControleUsuario;
import com.trabalhogc.controllers.ContaBancariaControl;
import com.trabalhogc.controllers.PixControl;
import com.trabalhogc.reps.ChavePixRepositoryImplementation;
import com.trabalhogc.reps.ContaBancariaRepositoryInMemory;
import com.trabalhogc.reps.UsuarioRepository;
import com.trabalhogc.reps.UsuarioRepositoryInMemory;

public class Main {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        
        // 1. Repositórios (Instanciando as memórias)
        ContaBancariaRepositoryInMemory repositorioConta = new ContaBancariaRepositoryInMemory();
        UsuarioRepository repositorioUsuario = new UsuarioRepositoryInMemory();
        ChavePixRepositoryImplementation repositorioChaves = new ChavePixRepositoryImplementation();
        
        // 2. Controllers
        ControleUsuario usuarioControl = new ControleUsuario(repositorioUsuario);
        ContaBancariaControl contaControl = new ContaBancariaControl(repositorioConta, repositorioUsuario);
        PixControl pixControl = new PixControl(repositorioConta, repositorioChaves);
        
        // 3. Boundaries
        TelaContaBoundary telaConta = new TelaContaBoundary(contaControl, pixControl); 
        TelaUsuarioBoundary telaUsuario = new TelaUsuarioBoundary(usuarioControl);
        TelaPixBoundary telaPix = new TelaPixBoundary(pixControl, repositorioConta); 

        while (true) {
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("1: Acessar conta bancária (Criar/Remover).");
            System.out.println("2: Realizar transferência Pix.");
            System.out.println("3: Acessar conta pessoal (Gerenciar Usuário).");
            System.out.println("0: Sair");
            System.out.print("Opção: ");

            String opcao = scan.nextLine().trim();

            switch (opcao) {
                case "1":
                    telaConta.exibirMenuConta();
                    break;

                case "2":
                    System.out.print("Insira o ID da sua conta (UUID de origem): ");
                    String idConta = scan.nextLine().trim();
                    try {
                        ContaBancaria contaLogada = repositorioConta.buscarPorId(UUID.fromString(idConta));
                        telaPix.setConta(contaLogada);
                        telaPix.exibirMenuPix();
                    } catch (IllegalArgumentException e) {
                        System.err.println("ID de conta inválido ou não encontrado.");
                    }
                    break;

                case "3":
                    exibirSubmenuUsuario(scan, telaUsuario);
                    break;

                case "0":
                    System.out.println("Saindo do sistema...");
                    scan.close();
                    return;

                default:
                    System.out.println("Opção inválida! Tente novamente.");
                    break;
            }
        }
    }

    private static void exibirSubmenuUsuario(Scanner scan, TelaUsuarioBoundary telaUsuario) {
        System.out.println("\n--- GERENCIAMENTO DE USUÁRIO ---");
        System.out.println("1: Cadastrar Novo Usuário");
        System.out.println("2: Atualizar Dados de Usuário");
        System.out.println("0: Voltar ao Menu Principal");
        System.out.print("Opção: ");

        String subOpcao = scan.nextLine().trim();

        switch (subOpcao) {
            case "1":
                telaUsuario.exibirFormularioCadastro();
                break;
            case "2":
                telaUsuario.capturarDadosAtualizacao();
                break;
            case "0":
                break;
            default:
                System.out.println("Opção inválida!");
                break;
        }
    }
}