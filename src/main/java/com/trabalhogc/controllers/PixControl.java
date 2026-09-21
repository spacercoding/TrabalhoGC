package com.trabalhogc.controllers;

import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.ReciboPix;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.ChavePixRepository;
import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.TransacaoPixRepository;
import java.util.Random;
import java.util.UUID;

public class PixControl {
    private ContaBancariaRepository repositorioDeContas;
    private ChavePixRepository repositorioDeChaves;
    private TransacaoPixRepository repositorioDeTransacoes;
    private ReciboPix recibo;

    public PixControl(ContaBancariaRepository repositorioDeContas, ChavePixRepository repositorioDeChaves) {
        this(repositorioDeContas, repositorioDeChaves, null);
    }

    public PixControl(ContaBancariaRepository repositorioDeContas, 
                      ChavePixRepository repositorioDeChaves, 
                      TransacaoPixRepository repositorioDeTransacoes) {
        this.repositorioDeContas = repositorioDeContas;
        this.repositorioDeChaves = repositorioDeChaves;
        this.repositorioDeTransacoes = repositorioDeTransacoes;
        this.recibo = new ReciboPix(0, "", "", "", "");
    }

    public ReciboPix associarChave(String valor, String tipo, UUID contaId) {
        ContaBancaria conta = repositorioDeContas.buscarPorId(contaId);

        if (conta == null) {
            throw new IllegalArgumentException("Conta não encontrada");
        }

        if (conta.getChavePix() != null) {
            throw new IllegalArgumentException("Conta já possui uma chave Pix cadastrada");
        }

        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("O valor da chave Pix não pode ser vazio");
        }

        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("O tipo da chave Pix não pode ser vazio");
        }

        tipo = tipo.toUpperCase().trim();

        if (!tipo.equals("CPF")
                && !tipo.equals("CNPJ")
                && !tipo.equals("EMAIL")
                && !tipo.equals("TELEFONE")) {
            throw new IllegalArgumentException(
                    "Tipo de chave inválido. Use CPF, CNPJ, Email ou Telefone"
            );
        }

        ReciboPix novaChavePix = new ReciboPix(
                0,
                valor,
                tipo,
                conta.getNumero(),
                null
        );

        repositorioDeChaves.salvar(novaChavePix);

        this.recibo = novaChavePix;

        conta.setChavePix(valor);

        return novaChavePix;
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
        receberValor(contaDestino, quantidade);

        // Gera e armazena o recibo para o histórico
        this.recibo = new ReciboPix(quantidade, contaDestino.getChavePix(), "chave_aleatoria", contaOrigem.getNumero(), contaDestino.getNumero());
    }

    public void receberValor(ContaBancaria contaDestino, double quantidade) {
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
        if (this.recibo != null && chaveASerValidada.equals(this.recibo.getChave())) {
            return true;
        }
        return false;
    }

    public TransacaoPix iniciarTransferencia(ContaBancaria contaOrigem, ContaBancaria contaDestino, double valor) {
        if (repositorioDeTransacoes == null) {
            throw new IllegalStateException("Repositório de transações não foi inicializado.");
        }
        TransacaoPix transacao = new TransacaoPix(contaOrigem, contaDestino, valor);
        return repositorioDeTransacoes.salvar(transacao);
    }

    public boolean cancelarTransacaoPendente(UUID transacaoId) {
        if (transacaoId == null) {
            throw new IllegalArgumentException("ID da transação não pode ser nulo.");
        }
        if (repositorioDeTransacoes == null) {
            throw new IllegalStateException("Repositório de transações não foi inicializado.");
        }

        TransacaoPix transacao = repositorioDeTransacoes.buscarPorId(transacaoId);
        if (transacao == null) {
            return false;
        }

        boolean cancelou = transacao.cancelar();
        if (cancelou) {
            repositorioDeTransacoes.salvar(transacao);
        }
        return cancelou;
    }

    public TransacaoPixRepository getRepositorioDeTransacoes() {
        return repositorioDeTransacoes;
    }

    public void setRepositorioDeTransacoes(TransacaoPixRepository repositorioDeTransacoes) {
        this.repositorioDeTransacoes = repositorioDeTransacoes;
    }
}