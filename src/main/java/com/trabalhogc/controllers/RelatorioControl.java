package com.trabalhogc.controllers;

import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.TransacaoPixRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class RelatorioControl {
    private final TransacaoPixRepository repositorioDeTransacoes;
    private static final DateTimeFormatter FORMATADOR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public RelatorioControl(TransacaoPixRepository repositorioDeTransacoes) {
        if (repositorioDeTransacoes == null) {
            throw new IllegalArgumentException("Repositório de transações não pode ser nulo.");
        }
        this.repositorioDeTransacoes = repositorioDeTransacoes;
    }

    public String gerarRelatorioPorUsuario(UUID usuarioId) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("ID do usuário não pode ser nulo.");
        }

        List<TransacaoPix> transacoes = repositorioDeTransacoes.buscarPorUsuario(usuarioId);

        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATÓRIO DE TRANSAÇÕES DO USUÁRIO ===\n");
        sb.append("Usuário ID: ").append(usuarioId).append("\n");
        sb.append("Data de Emissão: ")
                .append(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")).format(FORMATADOR))
                .append("\n");
        sb.append("---------------------------------------------------\n");

        if (transacoes.isEmpty()) {
            sb.append("Nenhuma transação encontrada para este usuário.\n");
            sb.append("===================================================\n");
            return sb.toString();
        }

        double totalEnviado = 0.0;
        double totalRecebido = 0.0;
        int concluidas = 0;
        int pendentes = 0;
        int canceladas = 0;
        int estornadas = 0;

        for (TransacaoPix t : transacoes) {
            boolean enviou = t.getOrigem() != null && usuarioId.equals(t.getOrigem().getUsuarioId());
            boolean recebeu = t.getDestino() != null && usuarioId.equals(t.getDestino().getUsuarioId());

            String tipoOperacao;
            if (enviou && recebeu) {
                tipoOperacao = "TRANSFERÊNCIA ENTRE CONTAS PRÓPRIAS";
            } else if (enviou) {
                tipoOperacao = "ENVIO (DÉBITO)";
                if (t.getStatus() == StatusTransacao.CONCLUIDA) {
                    totalEnviado += t.getValor();
                }
            } else {
                tipoOperacao = "RECEBIMENTO (CRÉDITO)";
                if (t.getStatus() == StatusTransacao.CONCLUIDA) {
                    totalRecebido += t.getValor();
                }
            }

            if (t.getStatus() == StatusTransacao.CONCLUIDA) {
                concluidas++;
            } else if (t.getStatus() == StatusTransacao.PENDENTE) {
                pendentes++;
            } else if (t.getStatus() == StatusTransacao.CANCELADA) {
                canceladas++;
            } else if (t.getStatus() == StatusTransacao.ESTORNADA) {
                estornadas++;
            }

            sb.append(String.format("ID: %s | Data: %s | Tipo: %s\n",
                    t.getId(),
                    t.getDataHora() != null ? t.getDataHora().format(FORMATADOR) : "N/D",
                    tipoOperacao));
            sb.append(String.format("   Valor: R$ %.2f | Status: %s\n", t.getValor(), t.getStatus()));
            if (t.getStatus() == StatusTransacao.ESTORNADA && t.getMotivoEstorno() != null) {
                sb.append(String.format("   Motivo Estorno: %s\n", t.getMotivoEstorno()));
            }
            sb.append(String.format("   Origem: %s | Destino: %s\n",
                    t.getOrigem() != null ? t.getOrigem().getNumero() : "N/D",
                    t.getDestino() != null ? t.getDestino().getNumero() : "N/D"));
            sb.append("---------------------------------------------------\n");
        }

        sb.append("RESUMO FINANCEIRO:\n");
        sb.append(String.format("Total Concluído Enviado: R$ %.2f\n", totalEnviado));
        sb.append(String.format("Total Concluído Recebido: R$ %.2f\n", totalRecebido));
        sb.append(String.format("Saldo Líquido no Período: R$ %.2f\n", (totalRecebido - totalEnviado)));
        sb.append(String.format("Status: %d concluída(s), %d pendente(s), %d cancelada(s), %d estornada(s)\n",
                concluidas, pendentes, canceladas, estornadas));
        sb.append("===================================================\n");

        return sb.toString();
    }

    public String gerarRelatorioPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("Datas de início e fim não podem ser nulas.");
        }
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Data inicial não pode ser posterior à data final.");
        }

        List<TransacaoPix> transacoes = repositorioDeTransacoes.buscarPorPeriodo(inicio, fim);
        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATÓRIO DE TRANSAÇÕES POR PERÍODO ===\n");
        sb.append(String.format("Período: %s até %s\n", inicio.format(FORMATADOR), fim.format(FORMATADOR)));
        sb.append("Total de transações encontradas: ").append(transacoes.size()).append("\n");
        sb.append("===================================================\n");
        return sb.toString();
    }
}
