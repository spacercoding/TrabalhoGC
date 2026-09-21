package com.trabalhogc.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.ChavePixRepository;
import com.trabalhogc.reps.ChavePixRepositoryImplementation;
import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.ContaBancariaRepositoryInMemory;
import com.trabalhogc.reps.TransacaoPixRepository;
import com.trabalhogc.reps.TransacaoPixRepositoryInMemory;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PixControlCancelarTransacaoTest {

    private ContaBancariaRepository repositorioConta;
    private ChavePixRepository repositorioChaves;
    private TransacaoPixRepository repositorioTransacoes;
    private PixControl pixControl;

    private ContaBancaria contaOrigem;
    private ContaBancaria contaDestino;

    @BeforeEach
    void setUp() {
        repositorioConta = new ContaBancariaRepositoryInMemory();
        repositorioChaves = new ChavePixRepositoryImplementation();
        repositorioTransacoes = new TransacaoPixRepositoryInMemory();

        pixControl = new PixControl(repositorioConta, repositorioChaves, repositorioTransacoes);

        UUID usuarioId1 = UUID.randomUUID();
        UUID usuarioId2 = UUID.randomUUID();

        contaOrigem = new ContaBancaria(usuarioId1, "0001", "12345-6", "origem@pix.com");
        contaDestino = new ContaBancaria(usuarioId2, "0001", "65432-1", "destino@pix.com");

        contaOrigem.creditar(500.0);
        repositorioConta.salvar(contaOrigem);
        repositorioConta.salvar(contaDestino);
    }

    @Test
    void deveCancelarTransacaoPendenteComSucesso() {
        TransacaoPix transacao = pixControl.iniciarTransferencia(contaOrigem, contaDestino, 100.0);
        assertNotNull(transacao);
        assertEquals(StatusTransacao.PENDENTE, transacao.getStatus());

        boolean cancelada = pixControl.cancelarTransacaoPendente(transacao.getId());

        assertTrue(cancelada, "Transação pendente deve ser cancelada com sucesso");
        TransacaoPix transacaoAtualizada = repositorioTransacoes.buscarPorId(transacao.getId());
        assertEquals(StatusTransacao.CANCELADA, transacaoAtualizada.getStatus());
    }

    @Test
    void naoDeveCancelarTransacaoJaConcluida() {
        TransacaoPix transacao = pixControl.iniciarTransferencia(contaOrigem, contaDestino, 100.0);
        transacao.setStatus(StatusTransacao.CONCLUIDA);
        repositorioTransacoes.salvar(transacao);

        boolean cancelada = pixControl.cancelarTransacaoPendente(transacao.getId());

        assertFalse(cancelada, "Transação já concluída não pode ser cancelada");
        TransacaoPix transacaoAtualizada = repositorioTransacoes.buscarPorId(transacao.getId());
        assertEquals(StatusTransacao.CONCLUIDA, transacaoAtualizada.getStatus());
    }

    @Test
    void naoDeveCancelarTransacaoJaCancelada() {
        TransacaoPix transacao = pixControl.iniciarTransferencia(contaOrigem, contaDestino, 100.0);
        pixControl.cancelarTransacaoPendente(transacao.getId());

        boolean cancelouNovamente = pixControl.cancelarTransacaoPendente(transacao.getId());

        assertFalse(cancelouNovamente, "Transação já cancelada não pode ser cancelada novamente");
    }

    @Test
    void deveRetornarFalseParaTransacaoInexistente() {
        UUID idInexistente = UUID.randomUUID();
        boolean cancelada = pixControl.cancelarTransacaoPendente(idInexistente);
        assertFalse(cancelada);
    }

    @Test
    void deveLancarExcecaoQuandoIdForNulo() {
        assertThrows(IllegalArgumentException.class, () -> {
            pixControl.cancelarTransacaoPendente(null);
        });
    }
}
