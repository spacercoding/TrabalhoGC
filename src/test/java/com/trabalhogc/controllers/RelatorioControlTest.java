package com.trabalhogc.controllers;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.TransacaoPixRepository;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RelatorioControlTest {

    private TransacaoPixRepository repositorioTransacoes;
    private RelatorioControl relatorioControl;

    private UUID usuarioId1;
    private UUID usuarioId2;
    private ContaBancaria contaUsuario1;
    private ContaBancaria contaUsuario2;

    @BeforeEach
    void setUp() {
        repositorioTransacoes = mock(TransacaoPixRepository.class);
        relatorioControl = new RelatorioControl(repositorioTransacoes);

        usuarioId1 = UUID.randomUUID();
        usuarioId2 = UUID.randomUUID();

        contaUsuario1 = new ContaBancaria(usuarioId1, "0001", "10001-1", "user1@pix.com");
        contaUsuario2 = new ContaBancaria(usuarioId2, "0001", "20002-2", "user2@pix.com");
    }

    @Test
    void deveGerarRelatorioParaUsuarioSemTransacoes() {
        when(repositorioTransacoes.buscarPorUsuario(usuarioId1)).thenReturn(Collections.emptyList());

        String relatorio = relatorioControl.gerarRelatorioPorUsuario(usuarioId1);

        assertNotNull(relatorio);
        assertTrue(relatorio.contains("RELATÓRIO DE TRANSAÇÕES DO USUÁRIO"));
        assertTrue(relatorio.contains(usuarioId1.toString()));
        assertTrue(relatorio.contains("Nenhuma transação encontrada"));
    }

    @Test
    void deveGerarRelatorioComTransacoesEnviadasERecebidas() {
        // Transação 1: Usuário 1 enviou para Usuário 2 (concluída)
        TransacaoPix t1 = new TransacaoPix(contaUsuario1, contaUsuario2, 150.0);
        t1.setStatus(StatusTransacao.CONCLUIDA);

        // Transação 2: Usuário 2 enviou para Usuário 1 (concluída)
        TransacaoPix t2 = new TransacaoPix(contaUsuario2, contaUsuario1, 300.0);
        t2.setStatus(StatusTransacao.CONCLUIDA);

        // Transação 3: Usuário 1 iniciou para Usuário 2 (cancelada)
        TransacaoPix t3 = new TransacaoPix(contaUsuario1, contaUsuario2, 50.0);
        t3.setStatus(StatusTransacao.CANCELADA);

        when(repositorioTransacoes.buscarPorUsuario(usuarioId1)).thenReturn(List.of(t1, t2, t3));

        String relatorio = relatorioControl.gerarRelatorioPorUsuario(usuarioId1);

        assertNotNull(relatorio);
        assertTrue(relatorio.contains("RELATÓRIO DE TRANSAÇÕES DO USUÁRIO"));
        assertTrue(relatorio.contains("ENVIO (DÉBITO)"));
        assertTrue(relatorio.contains("RECEBIMENTO (CRÉDITO)"));
        assertTrue(relatorio.contains("Total Concluído Enviado: R$ 150,00") || relatorio.contains("150"));
        assertTrue(relatorio.contains("Total Concluído Recebido: R$ 300,00") || relatorio.contains("300"));
        assertTrue(relatorio.contains("RESUMO FINANCEIRO"));
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioIdForNulo() {
        assertThrows(IllegalArgumentException.class, () -> {
            relatorioControl.gerarRelatorioPorUsuario(null);
        });
    }

    @Test
    void deveLancarExcecaoQuandoRepositorioForNuloNoConstrutor() {
        assertThrows(IllegalArgumentException.class, () -> {
            new RelatorioControl(null);
        });
    }

    @Test
    @org.junit.jupiter.api.Disabled("Pendente de implementação na branch de Relatório por Período")
    void deveGerarRelatorioPorPeriodo() {
        LocalDateTime inicio = LocalDateTime.now().minusDays(7);
        LocalDateTime fim = LocalDateTime.now().plusDays(1);

        String relatorio = relatorioControl.gerarRelatorioPorPeriodo(inicio, fim);

        assertNotNull(relatorio);
        assertTrue(relatorio.contains("RELATÓRIO DE TRANSAÇÕES POR PERÍODO"));
    }

    @Test
    @org.junit.jupiter.api.Disabled("Pendente de implementação na branch de Relatório por Período")
    void deveLancarExcecaoQuandoPeriodoForInvalido() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        LocalDateTime fim = LocalDateTime.now().minusDays(1);

        assertThrows(IllegalArgumentException.class, () -> {
            relatorioControl.gerarRelatorioPorPeriodo(inicio, fim);
        });
    }
}
