package com.trabalhogc.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.trabalhogc.model.ChavePix;
import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.TipoChavePix;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.ChavePixRepository;
import com.trabalhogc.reps.ChavePixRepositoryImplementation;
import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.ContaBancariaRepositoryInMemory;
import com.trabalhogc.reps.TransacaoPixRepository;
import com.trabalhogc.reps.TransacaoPixRepositoryInMemory;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PixControlLocalizacaoTest {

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

        contaOrigem.creditar(1000.0);
        repositorioConta.salvar(contaOrigem);
        repositorioConta.salvar(contaDestino);

        ChavePix chaveDestino = new ChavePix("destino@pix.com", TipoChavePix.EMAIL, contaDestino);
        repositorioChaves.salvar(chaveDestino);
    }

    @Test
    void deveRegistrarLocalizacaoCompletaNaTransacao() {
        TransacaoPix transacao = pixControl.iniciarTransferencia(
                contaOrigem, "destino@pix.com", 150.0,
                -3.7319, -38.5267, "Fortaleza", "CE"
        );

        assertNotNull(transacao);
        assertEquals(-3.7319, transacao.getLatitude());
        assertEquals(-38.5267, transacao.getLongitude());
        assertEquals("Fortaleza", transacao.getCidade());
        assertEquals("CE", transacao.getEstado());
        assertEquals("Fortaleza, CE", transacao.getLocalizacaoFormatada());
    }

    @Test
    void devePermitirTransacaoSemLocalizacao() {
        TransacaoPix transacao = pixControl.iniciarTransferencia(
                contaOrigem, "destino@pix.com", 50.0
        );

        assertNotNull(transacao);
        assertNull(transacao.getLatitude());
        assertNull(transacao.getLongitude());
        assertNull(transacao.getCidade());
        assertNull(transacao.getEstado());
        assertEquals("Localização não informada", transacao.getLocalizacaoFormatada());
    }

    @Test
    void deveRegistrarLocalizacaoEmPixAgendado() {
        TransacaoPix transacao = pixControl.agendarTransferencia(
                contaOrigem, "destino@pix.com", 150.0,
                LocalDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1),
                -3.7319, -38.5267, "Fortaleza", "CE");

        assertEquals(-3.7319, transacao.getLatitude());
        assertEquals(-38.5267, transacao.getLongitude());
        assertEquals("Fortaleza, CE", transacao.getLocalizacaoFormatada());
    }

    @Test
    void deveFormatarApenasCoordenadasQuandoCidadeNaoInformada() {
        TransacaoPix transacao = new TransacaoPix(
                contaOrigem, contaDestino, 70.0,
                -23.5505, -46.6333, null, null
        );

        assertEquals("-23.5505, -46.6333", transacao.getLocalizacaoFormatada());
    }

    @Test
    void deveRejeitarLatitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> {
            new TransacaoPix(contaOrigem, contaDestino, 100.0, 95.0, -38.5, "Fortaleza", "CE");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new TransacaoPix(contaOrigem, contaDestino, 100.0, -95.0, -38.5, "Fortaleza", "CE");
        });
    }

    @Test
    void deveRejeitarLongitudeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> {
            new TransacaoPix(contaOrigem, contaDestino, 100.0, -3.7, 185.0, "Fortaleza", "CE");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new TransacaoPix(contaOrigem, contaDestino, 100.0, -3.7, -185.0, "Fortaleza", "CE");
        });
    }
}
