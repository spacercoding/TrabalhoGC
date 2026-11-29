package com.trabalhogc.controllers;

import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.TransacaoPixRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RelatorioControl {
    private final TransacaoPixRepository repositorioDeTransacoes;
    private static final DateTimeFormatter FORMATADOR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final ZoneId ZONA_SAO_PAULO = ZoneId.of("America/Sao_Paulo");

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
        ResumoFinanceiro resumo = calcularResumo(usuarioId, transacoes);
        return formatarRelatorioUsuario(usuarioId, transacoes, resumo, null, null);
    }

    /**
     * Gera um resumo financeiro estruturado e a lista detalhada das transações do usuário,
     * permitindo filtragem opcional por intervalo de datas.
     */
    public Map<String, Object> gerarResumoDetalhadoPorUsuario(
            UUID usuarioId, LocalDateTime inicio, LocalDateTime fim) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("ID do usuário não pode ser nulo.");
        }
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Data inicial não pode ser posterior à data final.");
        }

        List<TransacaoPix> filtradas = repositorioDeTransacoes.buscarPorUsuario(usuarioId).stream()
                .filter(t -> dentroDoPeriodo(t, inicio, fim))
                .sorted(Comparator.comparing(TransacaoPix::getDataHora,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        ResumoFinanceiro resumo = calcularResumo(usuarioId, filtradas);

        List<Map<String, Object>> itens = new ArrayList<>(filtradas.size());
        for (TransacaoPix t : filtradas) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", t.getId());
            item.put("dataHora", t.getDataHora());
            item.put("tipo", resolverTipoResumo(usuarioId, t));
            item.put("valor", t.getValor());
            item.put("status", t.getStatus() != null ? t.getStatus().name() : null);
            item.put("origemNumero", t.getOrigem() != null ? t.getOrigem().getNumero() : "N/D");
            item.put("destinoNumero", t.getDestino() != null ? t.getDestino().getNumero() : "N/D");
            item.put("localizacao", t.getLocalizacaoFormatada());
            item.put("motivoEstorno", t.getMotivoEstorno());
            itens.add(item);
        }

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("usuarioId", usuarioId);
        resposta.put("emitidoEm", LocalDateTime.now(ZONA_SAO_PAULO));
        resposta.put("totalTransacoes", filtradas.size());
        resposta.put("totalEnviado", resumo.totalEnviado);
        resposta.put("totalRecebido", resumo.totalRecebido);
        resposta.put("quantidadeEnviadas", resumo.quantidadeEnviadas);
        resposta.put("quantidadeRecebidas", resumo.quantidadeRecebidas);
        resposta.put("saldoLiquido", resumo.totalRecebido - resumo.totalEnviado);
        resposta.put("maiorTransacao", resumo.maiorTransacao);
        resposta.put("ticketMedio", resumo.concluidas > 0
                ? (resumo.totalEnviado + resumo.totalRecebido) / resumo.concluidas
                : 0.0);
        resposta.put("concluidas", resumo.concluidas);
        resposta.put("pendentes", resumo.pendentes);
        resposta.put("canceladas", resumo.canceladas);
        resposta.put("estornadas", resumo.estornadas);
        resposta.put("transacoes", itens);
        resposta.put("relatorioTexto", formatarRelatorioUsuario(usuarioId, filtradas, resumo, inicio, fim));
        return resposta;
    }

    public String gerarRelatorioPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("Datas de início e fim não podem ser nulas.");
        }
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Data inicial não pode ser posterior à data final.");
        }

        List<TransacaoPix> transacoes = repositorioDeTransacoes.buscarPorPeriodo(inicio, fim);
        double volumeConcluido = 0.0;
        int concluidas = 0;
        int pendentes = 0;
        int canceladas = 0;
        int estornadas = 0;

        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATÓRIO DE TRANSAÇÕES POR PERÍODO ===\n");
        sb.append(String.format("Período: %s até %s\n", inicio.format(FORMATADOR), fim.format(FORMATADOR)));
        sb.append("Total de transações encontradas: ").append(transacoes.size()).append("\n");
        sb.append("---------------------------------------------------\n");

        for (TransacaoPix t : transacoes) {
            if (t.getStatus() == StatusTransacao.CONCLUIDA) {
                concluidas++;
                volumeConcluido += t.getValor() != null ? t.getValor() : 0.0;
            } else if (t.getStatus() == StatusTransacao.PENDENTE) {
                pendentes++;
            } else if (t.getStatus() == StatusTransacao.CANCELADA) {
                canceladas++;
            } else if (t.getStatus() == StatusTransacao.ESTORNADA) {
                estornadas++;
            }

            sb.append(String.format("ID: %s | Data: %s | Valor: R$ %.2f | Status: %s\n",
                    t.getId(),
                    t.getDataHora() != null ? t.getDataHora().format(FORMATADOR) : "N/D",
                    t.getValor(),
                    t.getStatus()));
        }

        sb.append("---------------------------------------------------\n");
        sb.append(String.format("Volume Concluído Movimentado: R$ %.2f\n", volumeConcluido));
        sb.append(String.format("Status: %d concluída(s), %d pendente(s), %d cancelada(s), %d estornada(s)\n",
                concluidas, pendentes, canceladas, estornadas));
        sb.append("===================================================\n");
        return sb.toString();
    }

    private boolean dentroDoPeriodo(TransacaoPix t, LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null && fim == null) {
            return true;
        }
        if (t.getDataHora() == null) {
            return false;
        }
        if (inicio != null && t.getDataHora().isBefore(inicio)) {
            return false;
        }
        return fim == null || !t.getDataHora().isAfter(fim);
    }

    private String resolverTipoOperacao(UUID usuarioId, TransacaoPix t) {
        boolean enviou = t.getOrigem() != null && usuarioId.equals(t.getOrigem().getUsuarioId());
        boolean recebeu = t.getDestino() != null && usuarioId.equals(t.getDestino().getUsuarioId());
        if (enviou && recebeu) {
            return "TRANSFERÊNCIA ENTRE CONTAS PRÓPRIAS";
        }
        return enviou ? "ENVIO (DÉBITO)" : "RECEBIMENTO (CRÉDITO)";
    }

    private String resolverTipoResumo(UUID usuarioId, TransacaoPix t) {
        boolean enviou = t.getOrigem() != null && usuarioId.equals(t.getOrigem().getUsuarioId());
        boolean recebeu = t.getDestino() != null && usuarioId.equals(t.getDestino().getUsuarioId());
        if (enviou && recebeu) {
            return "PROPRIA";
        }
        return enviou ? "ENVIO" : "RECEBIMENTO";
    }

    private ResumoFinanceiro calcularResumo(UUID usuarioId, List<TransacaoPix> transacoes) {
        ResumoFinanceiro resumo = new ResumoFinanceiro();
        for (TransacaoPix t : transacoes) {
            double valor = t.getValor() != null ? t.getValor() : 0.0;
            if (valor > resumo.maiorTransacao) {
                resumo.maiorTransacao = valor;
            }

            boolean enviou = t.getOrigem() != null && usuarioId.equals(t.getOrigem().getUsuarioId());
            boolean recebeu = t.getDestino() != null && usuarioId.equals(t.getDestino().getUsuarioId());

            if (t.getStatus() == StatusTransacao.CONCLUIDA) {
                resumo.concluidas++;
                if (enviou && !recebeu) {
                    resumo.totalEnviado += valor;
                    resumo.quantidadeEnviadas++;
                } else if (recebeu && !enviou) {
                    resumo.totalRecebido += valor;
                    resumo.quantidadeRecebidas++;
                }
            } else if (t.getStatus() == StatusTransacao.PENDENTE) {
                resumo.pendentes++;
            } else if (t.getStatus() == StatusTransacao.CANCELADA) {
                resumo.canceladas++;
            } else if (t.getStatus() == StatusTransacao.ESTORNADA) {
                resumo.estornadas++;
            }
        }
        return resumo;
    }

    private String formatarRelatorioUsuario(
            UUID usuarioId,
            List<TransacaoPix> transacoes,
            ResumoFinanceiro resumo,
            LocalDateTime inicio,
            LocalDateTime fim) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATÓRIO DE TRANSAÇÕES DO USUÁRIO ===\n");
        sb.append("Usuário ID: ").append(usuarioId).append("\n");
        sb.append("Data de Emissão: ")
                .append(LocalDateTime.now(ZONA_SAO_PAULO).format(FORMATADOR))
                .append("\n");
        if (inicio != null || fim != null) {
            sb.append("Período Filtrado: ")
                    .append(inicio != null ? inicio.format(FORMATADOR) : "Início")
                    .append(" até ")
                    .append(fim != null ? fim.format(FORMATADOR) : "Atual")
                    .append("\n");
        }
        sb.append("---------------------------------------------------\n");

        if (transacoes.isEmpty()) {
            sb.append("Nenhuma transação encontrada para este usuário.\n");
            sb.append("===================================================\n");
            return sb.toString();
        }

        for (TransacaoPix t : transacoes) {
            String tipoOperacao = resolverTipoOperacao(usuarioId, t);
            sb.append(String.format("ID: %s | Data: %s | Tipo: %s\n",
                    t.getId(),
                    t.getDataHora() != null ? t.getDataHora().format(FORMATADOR) : "N/D",
                    tipoOperacao));
            sb.append(String.format("   Valor: R$ %.2f | Status: %s\n", t.getValor(), t.getStatus()));
            if (t.getStatus() == StatusTransacao.ESTORNADA && t.getMotivoEstorno() != null) {
                sb.append(String.format("   Motivo Estorno: %s\n", t.getMotivoEstorno()));
            }
            sb.append(String.format("   Origem: %s | Destino: %s | Local: %s\n",
                    t.getOrigem() != null ? t.getOrigem().getNumero() : "N/D",
                    t.getDestino() != null ? t.getDestino().getNumero() : "N/D",
                    t.getLocalizacaoFormatada()));
            sb.append("---------------------------------------------------\n");
        }

        sb.append("RESUMO FINANCEIRO:\n");
        sb.append(String.format("Total Concluído Enviado: R$ %.2f\n", resumo.totalEnviado));
        sb.append(String.format("Total Concluído Recebido: R$ %.2f\n", resumo.totalRecebido));
        sb.append(String.format("Saldo Líquido no Período: R$ %.2f\n",
                (resumo.totalRecebido - resumo.totalEnviado)));
        sb.append(String.format("Maior Movimentação: R$ %.2f\n", resumo.maiorTransacao));
        sb.append(String.format("Status: %d concluída(s), %d pendente(s), %d cancelada(s), %d estornada(s)\n",
                resumo.concluidas, resumo.pendentes, resumo.canceladas, resumo.estornadas));
        sb.append("===================================================\n");

        return sb.toString();
    }

    private static class ResumoFinanceiro {
        double totalEnviado;
        double totalRecebido;
        double maiorTransacao;
        int quantidadeEnviadas;
        int quantidadeRecebidas;
        int concluidas;
        int pendentes;
        int canceladas;
        int estornadas;
    }
}
