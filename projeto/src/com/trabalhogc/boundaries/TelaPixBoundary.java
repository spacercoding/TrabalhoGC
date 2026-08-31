package com.trabalhogc.boundaries;

import com.trabalhogc.controllers.PixControl;
import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.ReciboPix;
import com.trabalhogc.reps.ContaBancariaRepositoryInMemory;
import java.util.Scanner;

public class TelaPixBoundary {

    private final PixControl controlador;
    private final Scanner scanner;
    private ContaBancaria conta;
    private ContaBancariaRepositoryInMemory repositorio;

    public TelaPixBoundary(ReciboPix pix, ContaBancaria conta, PixControl controlador) {
        this.controlador = controlador;
        this.scanner = new Scanner(System.in);
        this.conta = null;
    }

    public void exibirMenuPix() {
        String[] line;
        String chave;
        double valor = 0;

            while(true) {
            System.out.println(
                "Selecione uma opção:" +
            "1: Fazer uma transferência."
            //"2: Checkar histórico de transferências" +
            //"3: Ver dados atrelados as minhas tranferências"
            );

            System.out.println(

                "Informe o destinatário, a quantidade e o método de pix (chave aleatória, cpf ou telefone)."

            );

            line = scanner.nextLine().split(" ");

            if (Double.parseDouble(line[2]) > conta.getSaldo()) {
                //erro de saldo insuficiente
                valor = Double.parseDouble(line[2]);
            }

            if (line[3].equals("chave")) {

                //tratamento de erros e validação
                chave = controlador.gerarChaveAleatoria();

            } else if (line[3].equals("cpf")) {
                
                //validação cpf
                chave = line[3];

            } else {

                //validação num
                chave = line[3];

            }

            controlador.transferirValor(conta, repositorio.buscaPorChave(chave), valor);

            System.out.println(controlador.toString());


        }
    }
    
    public void setConta(ContaBancaria conta) {
        this.conta = conta;
    }

}