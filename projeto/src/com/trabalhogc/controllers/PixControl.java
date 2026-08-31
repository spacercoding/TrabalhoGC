package com.trabalhogc.controllers;

import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.ReciboPix;
import com.trabalhogc.reps.ChavePixRepository;
import com.trabalhogc.reps.ContaBancariaRepository;
import java.util.Random;
import java.util.UUID;

public class PixControl {
    private ContaBancariaRepository repositorioDeContas;
    private ChavePixRepository repositorioDeChaves;
    private ReciboPix recibo;

    public PixControl(ContaBancariaRepository repositorioDeContas, ChavePixRepository repositorioDeChaves) {
        this.repositorioDeContas = repositorioDeContas;
        this.repositorioDeChaves = repositorioDeChaves;
        this.recibo = new ReciboPix(0, "", "", "", "");
    }

    public String gerarChaveAleatoria() {
        Random gerador = new Random();
        String chaveGerada = "";
        int numGerado;

        while (true) {
            numGerado = gerador.nextInt(33, 126);

            if (numGerado == 34 || numGerado == 94 || numGerado == 96) {
                continue;
            }

            chaveGerada += (char) numGerado; // Transformando o ascii num caractere, senão ficava tudo número

            if (chaveGerada.length() == 32) {
                break;
            }
        }
        return chaveGerada;
    }

    public void transferirValor(ContaBancaria contaOrigem, ContaBancaria contaDestino, double quantidade) {
        if (contaOrigem == null) {
            throw new IllegalArgumentException("Conta de origem não pode ser nula.");
        }
        if (contaDestino == null) {
            throw new IllegalArgumentException("Conta de destino não pode ser nula.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade a ser transferida deve ser maior que zero.");
        }
        if (contaOrigem.getSaldo() < quantidade) {
            throw new IllegalArgumentException("Saldo insuficiente na conta de origem.");
        }

        // Realiza as operações financeiras
        contaOrigem.debitar(quantidade);
        contaDestino.creditar(quantidade);

        // Gera e armazena o recibo para o histórico
        this.recibo = new ReciboPix(quantidade, contaDestino.getChavePix(), "chave_aleatoria", contaOrigem.getNumero(), contaDestino.getNumero());
    }

    public boolean validarChave(String chaveASerValidada) {
        if (this.recibo != null && chaveASerValidada.equals(this.recibo.getChave())) {
            return true;
        }
        return false;
    }
}