package com.trabalhogc.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.TransacaoPixRepository;
import com.trabalhogc.reps.TransacaoPixRepositoryInMemory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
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
        repositorioTransacoes = new TransacaoPixRepositoryInMemory();
        relatorioControl = new RelatorioControl(repositorioTransacoes);

        usuarioId1 = UUID.randomUUID();
        usuarioId2 = UUID.randomUUID();

        contaUsuario1 = new ContaBancaria(usuarioId1, "0001", "10001-1", "user1@pix.com");
        contaUsuario2 = new ContaBancaria(usuarioId2, "0001", "20002-2", "user2@pix.com");
    }

    @Test
    void deveGerarRelatorioParaUsuarioSemTransacoes() {
        String relatorio = relatorioControl.gerarRelatorioPorUsuario(usuarioId1);

        assertNotNull(relatorio);
        assertTrue(relatorio.contains("RELATÓRIO DE TRANSAÇÕES DO USUÁRIO"));
        assertTrue(relatorio.contains(usuarioId1.toString()));
        assertTrue(relatorio.contains("Nenhuma transação encontrada"));
    }

    @Test
    void deveGerarRelatorioComTransacoesEnviadasERecebidas() {
        TransacaoPix t1 = new TransacaoPix(contaUsuario1, contaUsuario2, 150.0);
        t1.setStatus(StatusTransacao.CONCLUIDA);
        repositorioTransacoes.salvar(t1);

        TransacaoPix t2 = new TransacaoPix(contaUsuario2, contaUsuario1, 300.0);
        t2.setStatus(StatusTransacao.CONCLUIDA);
        repositorioTransacoes.salvar(t2);

        TransacaoPix t3 = new TransacaoPix(contaUsuario1, contaUsuario2, 50.0);
        t3.setStatus(StatusTransacao.CANCELADA);
        repositorioTransacoes.salvar(t3);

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
    void deveGerarResumoDetalhadoComFiltroDePeriodoEMetricas() {
        LocalDateTime agora = LocalDateTime.now();

        TransacaoPix antiga = new TransacaoPix(contaUsuario1, contaUsuario2, 900.0);
        antiga.setStatus(StatusTransacao.CONCLUIDA);
        antiga.setDataHora(agora.minusDays(20));
        repositorioTransacoes.salvar(antiga);

        TransacaoPix enviada = new TransacaoPix(contaUsuario1, contaUsuario2, 120.0, -3.73, -38.52, "Fortaleza", "CE");
        enviada.setStatus(StatusTransacao.CONCLUIDA);
        enviada.setDataHora(agora.minusDays(2));
        repositorioTransacoes.salvar(enviada);

        TransacaoPix recebida = new TransacaoPix(contaUsuario2, contaUsuario1, 320.0);
        recebida.setStatus(StatusTransacao.CONCLUIDA);
        recebida.setDataHora(agora.minusDays(1));
        repositorioTransacoes.salvar(recebida);

        TransacaoPix pendente = new TransacaoPix(contaUsuario1, contaUsuario2, 80.0);
        pendente.setStatus(StatusTransacao.PENDENTE);
        pendente.setDataHora(agora);
        repositorioTransacoes.salvar(pendente);

        Map<String, Object> resumo = relatorioControl.gerarResumoDetalhadoPorUsuario(
                usuarioId1, agora.minusDays(5), agora.plusMinutes(5));

        assertEquals(3, resumo.get("totalTransacoes"));
        assertEquals(120.0, (Double) resumo.get("totalEnviado"), 0.001);
        assertEquals(320.0, (Double) resumo.get("totalRecebido"), 0.001);
        assertEquals(200.0, (Double) resumo.get("saldoLiquido"), 0.001);
        assertEquals(320.0, (Double) resumo.get("maiorTransacao"), 0.001);
        assertEquals(220.0, (Double) resumo.get("ticketMedio"), 0.001);
        assertEquals(2, resumo.get("concluidas"));
        assertEquals(1, resumo.get("pendentes"));
        assertEquals(0, resumo.get("canceladas"));
        assertEquals(0, resumo.get("estornadas"));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> itens = (List<Map<String, Object>>) resumo.get("transacoes");
        assertEquals(3, itens.size());
        assertNotNull(resumo.get("relatorioTexto"));
    }

    @Test
    void deveGerarResumoDetalhadoZeradoQuandoNaoHouverTransacoesNoPeriodo() {
        Map<String, Object> resumo = relatorioControl.gerarResumoDetalhadoPorUsuario(
                usuarioId1, LocalDateTime.now().minusDays(2), LocalDateTime.now());

        assertEquals(0, resumo.get("totalTransacoes"));
        assertEquals(0.0, (Double) resumo.get("totalEnviado"), 0.001);
        assertEquals(0.0, (Double) resumo.get("totalRecebido"), 0.001);
        assertEquals(0.0, (Double) resumo.get("saldoLiquido"), 0.001);
        assertEquals(0.0, (Double) resumo.get("ticketMedio"), 0.001);
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioIdForNulo() {
        assertThrows(IllegalArgumentException.class, () -> {
            relatorioControl.gerarRelatorioPorUsuario(null);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            relatorioControl.gerarResumoDetalhadoPorUsuario(null, null, null);
        });
    }

    @Test
    void deveLancarExcecaoQuandoRepositorioForNuloNoConstrutor() {
        assertThrows(IllegalArgumentException.class, () -> {
            new RelatorioControl(null);
        });
    }

    @Test
    void deveGerarRelatorioPorPeriodo() {
        TransacaoPix t1 = new TransacaoPix(contaUsuario1, contaUsuario2, 250.0);
        t1.setStatus(StatusTransacao.CONCLUIDA);
        repositorioTransacoes.salvar(t1);

        LocalDateTime inicio = LocalDateTime.now().minusDays(7);
        LocalDateTime fim = LocalDateTime.now().plusDays(1);

        String relatorio = relatorioControl.gerarRelatorioPorPeriodo(inicio, fim);

        assertNotNull(relatorio);
        assertTrue(relatorio.contains("RELATÓRIO DE TRANSAÇÕES POR PERÍODO"));
        assertTrue(relatorio.contains("Total de transações encontradas: 1"));
    }

    @Test
    void deveLancarExcecaoQuandoPeriodoForInvalido() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        LocalDateTime fim = LocalDateTime.now().minusDays(1);

        assertThrows(IllegalArgumentException.class, () -> {
            relatorioControl.gerarRelatorioPorPeriodo(inicio, fim);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            relatorioControl.gerarResumoDetalhadoPorUsuario(usuarioId1, inicio, fim);
        });
    }
}
