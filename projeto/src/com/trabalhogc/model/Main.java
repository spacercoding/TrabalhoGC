package com.trabalhogc.model;

import java.util.UUID;
import java.util.Scanner;
import com.trabalhogc.boundaries.TelaContaBoundary;
import com.trabalhogc.boundaries.TelaPixBoundary;
import com.trabalhogc.reps.ContaBancariaRepositoryInMemory;

public class Main {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        String[] line;
        TelaContaBoundary telaConta = new TelaContaBoundary(null);
        TelaPixBoundary telaPix = new TelaPixBoundary(null, null, null);
        ContaBancariaRepositoryInMemory repositorio = new ContaBancariaRepositoryInMemory();

        while(true) {
            System.out.println("Selecione uma opção:\n" +
            "1:Acessar conta bancária.\n" +
            "2:Realizar transferência Pix.\n"
            //+ "3:Acessar conta pessoal."
            );

            line = scan.nextLine().split(" ");
            
            if (line[0].equals("1")) {
                telaConta.exibirFormularioConta();
            } else {
                System.out.println("Insira o id da sua conta.\n");
                line = scan.nextLine().split(" ");
                telaPix.setConta(repositorio.buscarPorId(UUID.fromString(line[0])));
                telaPix.exibirMenuPix();
            }
        }

    }
}
