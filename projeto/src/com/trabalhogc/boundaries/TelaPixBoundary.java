package com.trabalhogc.boundaries;

import com.trabalhogc.controllers.PixControl;
import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.ReciboPix;
import java.util.Scanner;

public class TelaPixBoundary {
    private final PixControl controlador;
    private final Scanner scanner;
    private ContaBancaria conta;

    public TelaPixBoundary(ReciboPix pix, ContaBancaria conta) {
        this.controlador = new PixControl();
        this.scanner = new Scanner(System.in);
        this.conta = conta;
    }

    public void exibirMenuPix() {
        String[] line;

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

            if (Integer.parseInt(line[2]) > conta.getSaldo()) {
                //erro de saldo insuficiente
            }

            if (line[3].equals("chave")) {

                //tratamento de erros e validação
                controlador.gerarChaveAleatoria();

            } else if (line[3].equals("cpf")) {
                
                //validação cpf

            } else {

                //validação num

            }

            System.out.println(controlador.toString());

        }
    }

}
