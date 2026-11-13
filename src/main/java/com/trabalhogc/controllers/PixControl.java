package com.trabalhogc.controllers;

import com.trabalhogc.model.ChavePix;
import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.ReciboPix;
import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TipoChavePix;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.ChavePixRepository;
import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.TransacaoPixRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class PixControl {
    private ContaBancariaRepository repositorioDeContas;
    private ChavePixRepository repositorioDeChaves;
    private TransacaoPixRepository repositorioDeTransacoes;
    private NotificacaoControl notificacaoControl;
    private ReciboPix recibo;

    public PixControl(ContaBancariaRepository repositorioDeContas, ChavePixRepository repositorioDeChaves) {
        this(repositorioDeContas, repositorioDeChaves, null, null);
    }

    public PixControl(ContaBancariaRepository repositorioDeContas,
            ChavePixRepository repositorioDeChaves,
            TransacaoPixRepository repositorioDeTransacoes) {
        this(repositorioDeContas, repositorioDeChaves, repositorioDeTransacoes, null);
    }

    public PixControl(ContaBancariaRepository repositorioDeContas,
            ChavePixRepository repositorioDeChaves,
            TransacaoPixRepository repositorioDeTransacoes,
            NotificacaoControl notificacaoControl) {
        this.repositorioDeContas = repositorioDeContas;
        this.repositorioDeChaves = repositorioDeChaves;
        this.repositorioDeTransacoes = repositorioDeTransacoes;
        this.notificacaoControl = notificacaoControl;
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

            chaveGerada += (char) numGerado;

            if (chaveGerada.length() == 32) {
                break;
            }
        }
        return chaveGerada;
    }

    public boolean validarChave(String valor, TipoChavePix tipo) {
        if (valor == null || valor.trim().isEmpty() || tipo == null) {
            return false;
        }
        return true;
    }

    public boolean validarChave(String chaveASerValidada) {
        if (this.recibo != null && chaveASerValidada.equals(this.recibo.getChave())) {
            return true;
        }
        return false;
    }

    public ChavePix associarChave(String valor, TipoChavePix tipo, UUID contaId) {
        ContaBancaria conta = repositorioDeContas.buscarPorId(contaId);

        if (conta == null) {
            throw new IllegalArgumentException("Conta não encontrada");
        }

        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("O valor da chave Pix não pode ser vazio");
        }

        if (tipo == null) {
            throw new IllegalArgumentException("O tipo da chave Pix não pode ser nulo");
        }

        ChavePix chave = new ChavePix(valor, tipo, conta);
        repositorioDeChaves.salvar(chave);
        try {
            if (conta.getChavesPix() != null) {
                conta.getChavesPix().add(chave);
            }
        } catch (Exception ignored) {
        }
        conta.setChavePix(valor);
        repositorioDeContas.salvar(conta);

        return chave;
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
                    "Tipo de chave inválido. Use CPF, CNPJ, Email ou Telefone");
        }

        ReciboPix novaChavePix = new ReciboPix(
                0,
                valor,
                tipo,
                conta.getNumero(),
                null);

        repositorioDeChaves.salvar(novaChavePix);

        this.recibo = novaChavePix;

        conta.setChavePix(valor);

        return novaChavePix;
    }

    public TransacaoPix iniciarTransferencia(ContaBancaria contaOrigem, String chaveDestino, Double valor) {
        if (repositorioDeTransacoes == null) {
            throw new IllegalStateException("Repositório de transações não foi inicializado.");
        }
        if (chaveDestino == null || chaveDestino.isBlank()) {
            throw new IllegalArgumentException("Chave de destino não pode ser nula ou vazia.");
        }

        ChavePix chave = repositorioDeChaves.buscarPorValor(chaveDestino);
        ContaBancaria contaDestino = chave != null ? chave.getContaBancaria() : null;

        if (contaDestino == null) {
            throw new IllegalArgumentException("Conta de destino não encontrada para a chave fornecida.");
        }

        verificarLimiteDiario(contaOrigem, valor);
        TransacaoPix transacao = new TransacaoPix(contaOrigem, contaDestino, valor);
        adicionarTransacaoAoHistorico(transacao);

        if (notificacaoControl != null && contaOrigem != null) {
            notificacaoControl.notificarUsuarioSobreTransacao(contaOrigem.getUsuarioId(), transacao);
        }

        return transacao;
    }

    public TransacaoPix iniciarTransferencia(ContaBancaria contaOrigem, ContaBancaria contaDestino, double valor) {
        if (repositorioDeTransacoes == null) {
            throw new IllegalStateException("Repositório de transações não foi inicializado.");
        }
        verificarLimiteDiario(contaOrigem, valor);
        TransacaoPix transacao = new TransacaoPix(contaOrigem, contaDestino, valor);
        adicionarTransacaoAoHistorico(transacao);
        return transacao;
    }

    public boolean executarTransacaoPix(UUID transacaoId) {
        if (transacaoId == null) {
            throw new IllegalArgumentException("ID da transação não pode ser nulo.");
        }
        if (repositorioDeTransacoes == null) {
            throw new IllegalStateException("Repositório de transações não foi inicializado.");
        }

        TransacaoPix transacao = repositorioDeTransacoes.buscarPorId(transacaoId);
        if (transacao == null || transacao.getStatus() != StatusTransacao.PENDENTE) {
            return false;
        } 

        ContaBancaria origem = transacao.getOrigem();
        ContaBancaria destino = transacao.getDestino();

        if (origem == null || destino == null || origem.getSaldo() < transacao.getValor()) {
            return false;
        }

        origem.debitar(transacao.getValor());
        destino.creditar(transacao.getValor());
        transacao.setStatus(StatusTransacao.CONCLUIDA);

        repositorioDeContas.salvar(origem);
        repositorioDeContas.salvar(destino);
        adicionarTransacaoAoHistorico(transacao);

        if (notificacaoControl != null) {
            notificacaoControl.notificarUsuarioSobreTransacao(origem.getUsuarioId(), transacao);
            notificacaoControl.notificarUsuarioSobreTransacao(destino.getUsuarioId(), transacao);
        }

        return true;
    }

    private void verificarLimiteDiario(ContaBancaria origem, double valor) {
        if (origem == null || origem.getId() == null) {
            return;
        }
        double limite = origem.getLimiteDiario();
        LocalDateTime inicio = LocalDate.now().atStartOfDay();
        LocalDateTime fim = inicio.plusDays(1);
        double totalDoDia = 0;
        for (TransacaoPix transacao : repositorioDeTransacoes.buscarPorConta(origem.getId())) {
            if (transacao.getStatus() == StatusTransacao.CANCELADA) {
                continue;
            }
            if (transacao.getOrigem() == null || !origem.getId().equals(transacao.getOrigem().getId())) {
                continue;
            }
            LocalDateTime data = transacao.getDataHora();
            if (data != null && !data.isBefore(inicio) && data.isBefore(fim)) {
                totalDoDia += transacao.getValor();
            }
        }
        if (totalDoDia + valor > limite) {
            throw new IllegalArgumentException(
                    "Limite diário de transações excedido. Limite: R$ " + limite + ". Já usado hoje: R$ " + totalDoDia);
        }
    }

    public void adicionarTransacaoAoHistorico(TransacaoPix transacao) {
        if (transacao == null) {
            throw new IllegalArgumentException("Transação não pode ser nula.");
        }
        if (repositorioDeTransacoes == null) {
            throw new IllegalStateException("Repositório de transações não foi inicializado.");
        }
        repositorioDeTransacoes.salvar(transacao);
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

    public List<TransacaoPix> listarTodasTransacoes() {
        if (repositorioDeTransacoes == null) {
            return new ArrayList<>();
        }
        List<TransacaoPix> todas = new ArrayList<>();
        todas.addAll(repositorioDeTransacoes.buscarPorStatus(StatusTransacao.PENDENTE));
        todas.addAll(repositorioDeTransacoes.buscarPorStatus(StatusTransacao.CONCLUIDA));
        todas.addAll(repositorioDeTransacoes.buscarPorStatus(StatusTransacao.CANCELADA));
        return todas;
    }

    public List<TransacaoPix> filtrarTransacoesPorData(LocalDateTime inicio, LocalDateTime fim) {
        if (repositorioDeTransacoes == null) {
            return new ArrayList<>();
        }
        return repositorioDeTransacoes.buscarPorPeriodo(inicio, fim);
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

        contaOrigem.debitar(quantidade);
        receberValor(contaDestino, quantidade);

        this.recibo = new ReciboPix(quantidade, contaDestino.getChavePix(), "chave_aleatoria", contaOrigem.getNumero(),
                contaDestino.getNumero());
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

    public TransacaoPixRepository getRepositorioDeTransacoes() {
        return repositorioDeTransacoes;
    }

    public void setRepositorioDeTransacoes(TransacaoPixRepository repositorioDeTransacoes) {
        this.repositorioDeTransacoes = repositorioDeTransacoes;
    }

    public NotificacaoControl getNotificacaoControl() {
        return notificacaoControl;
    }

    public void setNotificacaoControl(NotificacaoControl notificacaoControl) {
        this.notificacaoControl = notificacaoControl;
    }
}