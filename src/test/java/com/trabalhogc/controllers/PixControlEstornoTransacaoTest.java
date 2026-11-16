package com.trabalhogc.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

class PixControlEstornoTransacaoTest {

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
    void deveEstornarTransacaoConcluidaComSucesso() {
        TransacaoPix transacao = pixControl.iniciarTransferencia(contaOrigem, contaDestino, 150.0);
        boolean executou = pixControl.executarTransacaoPix(transacao.getId());
        assertTrue(executou, "Transação deve ser executada com sucesso antes do estorno");

        // Verifica saldos pós-execução
        assertEquals(350.0, contaOrigem.getSaldo());
        assertEquals(150.0, contaDestino.getSaldo());

        // Realiza o estorno por transação indevida
        boolean estornou = pixControl.estornarTransacaoPix(
            transacao.getId(), "Suspeita de fraude", contaDestino.getUsuarioId());
        assertTrue(estornou, "Estorno deve ser realizado com sucesso");

        // Verifica que os saldos foram revertidos
        assertEquals(500.0, contaOrigem.getSaldo(), "Saldo da origem deve ser restituído");
        assertEquals(0.0, contaDestino.getSaldo(), "Saldo do destino deve ser debitado");

        TransacaoPix transacaoAtualizada = repositorioTransacoes.buscarPorId(transacao.getId());
        assertEquals(StatusTransacao.ESTORNADA, transacaoAtualizada.getStatus());
        assertEquals("Suspeita de fraude", transacaoAtualizada.getMotivoEstorno());
        assertNotNull(transacaoAtualizada.getDataEstorno());
    }

    @Test
    void naoDeveEstornarTransacaoPendente() {
        TransacaoPix transacao = pixControl.iniciarTransferencia(contaOrigem, contaDestino, 100.0);
        assertEquals(StatusTransacao.PENDENTE, transacao.getStatus());

        assertThrows(IllegalStateException.class, () -> {
                pixControl.estornarTransacaoPix(
                    transacao.getId(), "Tentativa indevida", contaDestino.getUsuarioId());
        });
    }

    @Test
    void naoDeveEstornarTransacaoJaCancelada() {
        TransacaoPix transacao = pixControl.iniciarTransferencia(contaOrigem, contaDestino, 100.0);
        pixControl.cancelarTransacaoPendente(transacao.getId());

        assertThrows(IllegalStateException.class, () -> {
                pixControl.estornarTransacaoPix(
                    transacao.getId(), "Tentativa indevida", contaDestino.getUsuarioId());
        });
    }

    @Test
    void naoDeveEstornarTransacaoJaEstornada() {
        TransacaoPix transacao = pixControl.iniciarTransferencia(contaOrigem, contaDestino, 100.0);
        pixControl.executarTransacaoPix(transacao.getId());
        pixControl.estornarTransacaoPix(transacao.getId(), "Estorno 1", contaDestino.getUsuarioId());

        assertThrows(IllegalStateException.class, () -> {
                pixControl.estornarTransacaoPix(
                    transacao.getId(), "Estorno duplicado", contaDestino.getUsuarioId());
        });
    }

    @Test
    void naoDeveEstornarSeDestinoNaoTiverSaldoSuficiente() {
        TransacaoPix transacao = pixControl.iniciarTransferencia(contaOrigem, contaDestino, 200.0);
        pixControl.executarTransacaoPix(transacao.getId());

        // Simula que o destino gastou parte do dinheiro
        contaDestino.debitar(150.0);
        repositorioConta.salvar(contaDestino);
        assertEquals(50.0, contaDestino.getSaldo());

        // Tentar estornar 200 tendo apenas 50 deve falhar
        assertThrows(IllegalStateException.class, () -> {
                pixControl.estornarTransacaoPix(
                    transacao.getId(), "Sem saldo no destino", contaDestino.getUsuarioId());
        });
    }

    @Test
    void deveLancarExcecaoQuandoIdForNuloOuInexistente() {
        assertThrows(IllegalArgumentException.class, () -> {
            pixControl.estornarTransacaoPix(null, null, contaDestino.getUsuarioId());
        });

        assertThrows(IllegalArgumentException.class, () -> {
            pixControl.estornarTransacaoPix(UUID.randomUUID(), null, contaDestino.getUsuarioId());
        });
    }

    @Test
    void naoDevePermitirQueRemetenteEstornePixRecebidoPorOutraConta() {
        TransacaoPix transacao = pixControl.iniciarTransferencia(contaOrigem, contaDestino, 100.0);
        pixControl.executarTransacaoPix(transacao.getId());

        assertThrows(SecurityException.class, () -> pixControl.estornarTransacaoPix(
                transacao.getId(), "Tentativa do remetente", contaOrigem.getUsuarioId()));
        assertEquals(StatusTransacao.CONCLUIDA, transacao.getStatus());
        assertEquals(400.0, contaOrigem.getSaldo());
        assertEquals(100.0, contaDestino.getSaldo());
    }
}

