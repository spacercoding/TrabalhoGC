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

    public PixControl(ContaBancariaRepository repositorioDeContas, ChavePixRepository repositorioDeChaves){
        this.repositorioDeChaves = repositorioDeChaves;
        this.recibo = new ReciboPix(0, null, null, null, null);

    }

    public ReciboPix associarChave(String valor, String tipo, UUID contaId) {
        ContaBancaria conta = repositorioDeContas.buscarPorId(contaId);

        if (conta.getChavePix() != null) {
            throw new IllegalArgumentException("Conta já possui uma chave pix cadastrada");
        }

        ReciboPix novaChavePix = new ReciboPix(0, "", tipo, conta.getNumero(), null);
        gerarChaveAleatoria();
        novaChavePix.setChave(recibo.getChave());
        
        repositorioDeChaves.salvar(novaChavePix);
        this.recibo = novaChavePix;
        conta.setChavePix(novaChavePix.getChave());

        return novaChavePix;
    }

    public String gerarChaveAleatoria() {
        Random gerador = new Random();
        String chaveGerada = "";
        int numGerado;

        while (true) {
            numGerado = gerador.nextInt(33, 126);

            if (numGerado == 34 || numGerado == 94 || numGerado == 96){
                continue;
            }

            chaveGerada += Integer.toString(numGerado);

            if (chaveGerada.length() == 32) {
                break;
            }
        }

        this.recibo.setChave(chaveGerada);

        return chaveGerada;
    }

    public void transferirValor(ContaBancaria contaOrigem, ContaBancaria contaDestino, double quantidade) {
        if (this.recibo.getChave() == null || this.recibo.getChave().isBlank()) {
            throw new IllegalArgumentException("Chave Pix não pode ser nula ou vazia.");
        }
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
        contaOrigem.debitar(quantidade);
        receberValor(contaDestino, quantidade);
        this.recibo.setValor(quantidade);
        this.recibo.setRemetente(contaOrigem.getNumero());
        this.recibo.setDestinatario(contaDestino.getNumero());
    }

    private void receberValor(ContaBancaria contaDestino, double quantidade) {
        if (this.recibo.getChave() == null || this.recibo.getChave().isBlank()) {
            throw new IllegalStateException("Chave não pode ser nula ou vazia.");
        }
        if (contaDestino == null) {
            throw new IllegalArgumentException("Conta de destino não pode ser nula.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero.");
        }
        contaDestino.creditar(quantidade);
        this.recibo.setValor(quantidade);
        this.recibo.setDestinatario(contaDestino.getNumero());
    }

    public boolean validarChave(String chaveASerValidada) {

        if (chaveASerValidada.equals(this.recibo.getChave())) {
            return true;
        }
        
        return false;
    }
    
}