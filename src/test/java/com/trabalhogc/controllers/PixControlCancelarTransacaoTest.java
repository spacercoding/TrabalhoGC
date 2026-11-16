package com.trabalhogc.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.ChavePix;
import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.model.TipoChavePix;
import com.trabalhogc.reps.ChavePixRepository;
import com.trabalhogc.reps.ChavePixRepositoryImplementation;
import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.ContaBancariaRepositoryInMemory;
import com.trabalhogc.reps.TransacaoPixRepository;
import com.trabalhogc.reps.TransacaoPixRepositoryInMemory;
import java.util.UUID;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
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

    @Test
    void deveAgendarPixSemDebitarSaldoImediatamente() {
        repositorioChaves.salvar(new ChavePix("destino@pix.com", TipoChavePix.EMAIL, contaDestino));
        LocalDateTime dataAgendamento = LocalDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1);

        TransacaoPix transacao = pixControl.agendarTransferencia(
                contaOrigem, "destino@pix.com", 100.0, dataAgendamento);

        assertEquals(StatusTransacao.PENDENTE, transacao.getStatus());
        assertEquals(dataAgendamento, transacao.getDataAgendamento());
        assertEquals(500.0, contaOrigem.getSaldo());
        assertEquals(0.0, contaDestino.getSaldo());
    }

    @Test
    void naoDeveExecutarPixAgendadoAntesDaData() {
        repositorioChaves.salvar(new ChavePix("destino@pix.com", TipoChavePix.EMAIL, contaDestino));
        TransacaoPix transacao = pixControl.agendarTransferencia(
                contaOrigem, "destino@pix.com", 100.0,
                LocalDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1));

        assertFalse(pixControl.executarTransacaoPix(transacao.getId()));
        assertEquals(500.0, contaOrigem.getSaldo());
        assertEquals(StatusTransacao.PENDENTE, transacao.getStatus());
    }

    @Test
    void deveExecutarPixAgendadoQuandoDataForAtingida() {
        repositorioChaves.salvar(new ChavePix("destino@pix.com", TipoChavePix.EMAIL, contaDestino));
        TransacaoPix transacao = pixControl.agendarTransferencia(
                contaOrigem, "destino@pix.com", 100.0,
                LocalDateTime.now(ZoneId.of("America/Sao_Paulo")).plusMinutes(1));
        transacao.setDataAgendamento(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")).minusSeconds(1));
        repositorioTransacoes.salvar(transacao);

        pixControl.executarAgendamentosPendentes();

        assertEquals(StatusTransacao.CONCLUIDA, transacao.getStatus());
        assertEquals(400.0, contaOrigem.getSaldo());
        assertEquals(100.0, contaDestino.getSaldo());
    }

    @Test
    void naoDeveAceitarAgendamentoNoPassado() {
        repositorioChaves.salvar(new ChavePix("destino@pix.com", TipoChavePix.EMAIL, contaDestino));

        assertThrows(IllegalArgumentException.class, () -> pixControl.agendarTransferencia(
                contaOrigem, "destino@pix.com", 100.0,
                LocalDateTime.now(ZoneId.of("America/Sao_Paulo")).minusMinutes(1)));
    }

    @Test
    void naoDeveAgendarValorAcimaDoLimiteParaHorarioNoturno() {
        ZoneId zona = ZoneId.of("America/Sao_Paulo");
        LocalDateTime agora = LocalDateTime.of(2026, 11, 16, 20, 0);
        Clock clockFixo = Clock.fixed(agora.atZone(zona).toInstant(), zona);
        PixControl controleComRelogioFixo = new PixControl(
                repositorioConta, repositorioChaves, repositorioTransacoes, null, clockFixo);
        repositorioChaves.salvar(new ChavePix("destino@pix.com", TipoChavePix.EMAIL, contaDestino));

        assertThrows(IllegalArgumentException.class, () -> controleComRelogioFixo.agendarTransferencia(
                contaOrigem, "destino@pix.com", 2000.01,
                LocalDateTime.of(2026, 11, 16, 21, 30)));
    }
}
