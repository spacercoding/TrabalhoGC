package com.trabalhogc.boundaries;

import com.trabalhogc.controllers.RelatorioControl;
import java.util.Scanner;
import java.util.UUID;

public class TelaRelatorioBoundary {
    private final RelatorioControl controlador;
    private final Scanner scanner;

    public TelaRelatorioBoundary(RelatorioControl controlador) {
        this.controlador = controlador;
        this.scanner = new Scanner(System.in);
    }

    public void solicitarRelatorioUsuario() {
        try {
            System.out.print("Informe o ID do usuário (UUID): ");
            String idStr = scanner.nextLine().trim();
            UUID usuarioId = UUID.fromString(idStr);

            String relatorio = controlador.gerarRelatorioPorUsuario(usuarioId);
            exibirRelatorio(relatorio);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao gerar relatório: " + e.getMessage());
        }
    }

    public void solicitarRelatorioPeriodo() {
        System.out.println("Funcionalidade de relatório por período.");
    }

    public void exibirRelatorio(String relatorio) {
        System.out.println("\n" + relatorio);
    }
}
