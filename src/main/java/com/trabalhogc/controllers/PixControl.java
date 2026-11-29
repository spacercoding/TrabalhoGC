package com.trabalhogc.controllers;

import com.trabalhogc.model.ChavePix;
import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.ReciboPix;
import com.trabalhogc.model.StatusConta;
import com.trabalhogc.model.StatusTransacao;
import com.trabalhogc.model.TipoChavePix;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.reps.ChavePixRepository;
import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.TransacaoPixRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Clock;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import io.micrometer.core.instrument.Counter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PixControl {
    private static final Logger logger = LoggerFactory.getLogger(PixControl.class);
    private static final double LIMITE_TRANSFERENCIA_NOTURNA = 2000.0;
    private static final int LIMITE_TRANSACOES_ANTIFRAUDE = 3;
    private static final double LIMITE_VALOR_ANTIFRAUDE = 2000.0;
    private static final long JANELA_ANTIFRAUDE_SEGUNDOS = 60;
    private static final LocalTime INICIO_HORARIO_NOTURNO = LocalTime.of(21, 0);
    private static final LocalTime FIM_HORARIO_NOTURNO = LocalTime.of(6, 0);
    private ContaBancariaRepository repositorioDeContas;
    private ChavePixRepository repositorioDeChaves;
    private TransacaoPixRepository repositorioDeTransacoes;
    private NotificacaoControl notificacaoControl;
    private Counter pixAmountCounter;
    private ReciboPix recibo;
    private Clock clock;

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
        this(repositorioDeContas, repositorioDeChaves, repositorioDeTransacoes, notificacaoControl,
                Clock.system(ZoneId.of("America/Sao_Paulo")));
    }

    public PixControl(ContaBancariaRepository repositorioDeContas,
            ChavePixRepository repositorioDeChaves,
            TransacaoPixRepository repositorioDeTransacoes,
            NotificacaoControl notificacaoControl,
            Clock clock) {
        this.repositorioDeContas = repositorioDeContas;
        this.repositorioDeChaves = repositorioDeChaves;
        this.repositorioDeTransacoes = repositorioDeTransacoes;
        this.notificacaoControl = notificacaoControl;
        this.clock = clock;
        this.recibo = new ReciboPix(0, "", "", "", "");
    }

    public void setPixAmountCounter(Counter pixAmountCounter) {
        this.pixAmountCounter = pixAmountCounter;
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
                boolean exists = conta.getChavesPix().stream()
                        .anyMatch(k -> valor.equalsIgnoreCase(k.getValor()));
                if (!exists) {
                    conta.getChavesPix().add(chave);
                }
            }
        } catch (Exception ignored) {
        }
        if (conta.getChavePix() == null || conta.getChavePix().isBlank()) {
            conta.setChavePix(valor);
        }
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

    public void editarChave(String valor, String tipo, UUID contaId) {
        ContaBancaria conta = repositorioDeContas.buscarPorId(contaId);

        repositorioDeChaves.deletarPorValor(valor);
        conta.setChavePix(null);
        conta.setChavePix(associarChave(valor, tipo, contaId).getChave());

    }

    public TransacaoPix iniciarTransferencia(ContaBancaria contaOrigem, String chaveDestino, Double valor) {
        return iniciarTransferencia(contaOrigem, chaveDestino, valor, null, null, null, null);
    }

    public TransacaoPix iniciarTransferencia(ContaBancaria contaOrigem, String chaveDestino, Double valor,
            Double latitude, Double longitude, String cidade, String estado) {
        if (repositorioDeTransacoes == null) {
            throw new IllegalStateException("Repositório de transações não foi inicializado.");
        }
        validarContaAtiva(contaOrigem);
        if (chaveDestino == null || chaveDestino.isBlank()) {
            throw new IllegalArgumentException("Chave de destino não pode ser nula ou vazia.");
        }
        validarLimiteNoturno(valor);

        ChavePix chave = repositorioDeChaves != null ? repositorioDeChaves.buscarPorValor(chaveDestino.trim()) : null;
        ContaBancaria contaDestino = chave != null ? chave.getContaBancaria() : null;

        if (contaDestino == null && repositorioDeContas != null) {
            contaDestino = repositorioDeContas.buscaPorChave(chaveDestino.trim());
        }

        if (contaDestino == null) {
            throw new IllegalArgumentException("Conta de destino não encontrada para a chave fornecida.");
        }

        TransacaoPix transacao = new TransacaoPix(contaOrigem, contaDestino, valor, latitude, longitude, cidade, estado);
        adicionarTransacaoAoHistorico(transacao);

        if (notificacaoControl != null && contaOrigem != null) {
            notificacaoControl.notificarUsuarioSobreTransacao(contaOrigem.getUsuarioId(), transacao);
            notificacaoControl.notificarUsuarioSobreTransacao(contaDestino.getUsuarioId(), transacao);
        }

        return transacao;
    }

    public TransacaoPix agendarTransferencia(ContaBancaria contaOrigem, String chaveDestino,
            Double valor, LocalDateTime dataAgendamento) {
        return agendarTransferencia(contaOrigem, chaveDestino, valor, dataAgendamento,
                null, null, null, null);
    }

    public TransacaoPix agendarTransferencia(ContaBancaria contaOrigem, String chaveDestino,
            Double valor, LocalDateTime dataAgendamento, Double latitude, Double longitude,
            String cidade, String estado) {
        LocalDateTime agora = LocalDateTime.now(clock);
        if (dataAgendamento == null || !dataAgendamento.isAfter(agora)) {
            throw new IllegalArgumentException("A data do agendamento deve ser futura.");
        }
        if (chaveDestino == null || chaveDestino.isBlank()) {
            throw new IllegalArgumentException("Chave de destino não pode ser nula ou vazia.");
        }
        if (repositorioDeTransacoes == null) {
            throw new IllegalStateException("Repositório de transações não foi inicializado.");
        }
        validarContaAtiva(contaOrigem);
        validarLimiteNoturno(valor, dataAgendamento.toLocalTime());

        ChavePix chave = repositorioDeChaves != null ? repositorioDeChaves.buscarPorValor(chaveDestino.trim()) : null;
        ContaBancaria contaDestino = chave != null ? chave.getContaBancaria() : null;
        if (contaDestino == null && repositorioDeContas != null) {
            contaDestino = repositorioDeContas.buscaPorChave(chaveDestino.trim());
        }
        if (contaDestino == null) {
            throw new IllegalArgumentException("Conta de destino não encontrada para a chave fornecida.");
        }

        TransacaoPix transacao = new TransacaoPix(
            contaOrigem, contaDestino, valor, latitude, longitude, cidade, estado);
        transacao.setDataAgendamento(dataAgendamento);
        adicionarTransacaoAoHistorico(transacao);
        return transacao;
    }

    public TransacaoPix iniciarTransferencia(ContaBancaria contaOrigem, ContaBancaria contaDestino, double valor) {
        return iniciarTransferencia(contaOrigem, contaDestino, valor, null, null, null, null);
    }

    public TransacaoPix iniciarTransferencia(ContaBancaria contaOrigem, ContaBancaria contaDestino, double valor,
            Double latitude, Double longitude, String cidade, String estado) {
        if (repositorioDeTransacoes == null) {
            throw new IllegalStateException("Repositório de transações não foi inicializado.");
        }
        validarContaAtiva(contaOrigem);
        validarLimiteNoturno(valor);
        TransacaoPix transacao = new TransacaoPix(contaOrigem, contaDestino, valor, latitude, longitude, cidade, estado);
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
        if (transacao.getDataAgendamento() != null
            && LocalDateTime.now(clock).isBefore(transacao.getDataAgendamento())) {
            return false;
        }
        validarLimiteNoturno(transacao.getValor());

        ContaBancaria origem = transacao.getOrigem();
        ContaBancaria destino = transacao.getDestino();

        if (origem == null || destino == null || origem.getSaldo() < transacao.getValor()) {
            return false;
        }
        if (origem.getStatus() == StatusConta.BLOQUEADA) {
            return false;
        }

        LocalDateTime dataConclusao = LocalDateTime.now(clock);
        origem.debitar(transacao.getValor());
        destino.creditar(transacao.getValor());
        transacao.setStatus(StatusTransacao.CONCLUIDA);
        transacao.setDataHora(dataConclusao);

        repositorioDeContas.salvar(origem);
        repositorioDeContas.salvar(destino);
        adicionarTransacaoAoHistorico(transacao);
        aplicarRegraAntifraude(origem, dataConclusao);

        if (notificacaoControl != null) {
            notificacaoControl.notificarUsuarioSobreTransacao(origem.getUsuarioId(), transacao);
            notificacaoControl.notificarUsuarioSobreTransacao(destino.getUsuarioId(), transacao);
        }

        if (pixAmountCounter != null && transacao.getValor() != null) {
            pixAmountCounter.increment(transacao.getValor());
        }

        return true;
    }

    public void executarAgendamentosPendentes() {
        if (repositorioDeTransacoes == null) {
            return;
        }
        LocalDateTime agora = LocalDateTime.now(clock);
        for (TransacaoPix transacao : repositorioDeTransacoes.buscarPorStatus(StatusTransacao.PENDENTE)) {
            if (transacao.getDataAgendamento() != null && !transacao.getDataAgendamento().isAfter(agora)) {
                try {
                    boolean executada = executarTransacaoPix(transacao.getId());
                    if (executada) {
                        logger.info("Pix agendado {} executado com sucesso.", transacao.getId());
                    } else {
                        logger.warn("Pix agendado {} permaneceu pendente; verifique saldo e dados da transação.",
                                transacao.getId());
                    }
                } catch (RuntimeException e) {
                    logger.error("Falha ao executar Pix agendado {}. A próxima execução tentará novamente.",
                            transacao.getId(), e);
                }
            }
        }
    }

    public TransacaoPix buscarTransacaoPorId(UUID transacaoId) {
        if (repositorioDeTransacoes == null || transacaoId == null) {
            return null;
        }
        return repositorioDeTransacoes.buscarPorId(transacaoId);
    }

    private void validarLimiteNoturno(Double valor) {
        validarLimiteNoturno(valor, LocalTime.now(clock));
    }

    private void validarContaAtiva(ContaBancaria conta) {
        if (conta != null && conta.getStatus() == StatusConta.BLOQUEADA) {
            throw new IllegalStateException(
                    "Conta bloqueada por segurança. Entre em contato com o suporte.");
        }
    }

    private void aplicarRegraAntifraude(ContaBancaria contaOrigem, LocalDateTime dataConclusao) {
        if (contaOrigem.getUsuarioId() == null) {
            return;
        }

        LocalDateTime inicioJanela = dataConclusao.minusSeconds(JANELA_ANTIFRAUDE_SEGUNDOS);
        List<TransacaoPix> transacoesRecentes = repositorioDeTransacoes
                .buscarPorUsuario(contaOrigem.getUsuarioId())
                .stream()
                .filter(transacao -> transacao.getStatus() == StatusTransacao.CONCLUIDA)
                .filter(transacao -> transacao.getOrigem() != null
                        && contaOrigem.getUsuarioId().equals(transacao.getOrigem().getUsuarioId()))
                .filter(transacao -> transacao.getDataHora() != null
                        && !transacao.getDataHora().isBefore(inicioJanela)
                        && !transacao.getDataHora().isAfter(dataConclusao))
                .toList();

        BigDecimal valorTotal = transacoesRecentes.stream()
                .map(transacao -> BigDecimal.valueOf(transacao.getValor()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (transacoesRecentes.size() >= LIMITE_TRANSACOES_ANTIFRAUDE
                && valorTotal.compareTo(BigDecimal.valueOf(LIMITE_VALOR_ANTIFRAUDE)) >= 0
                && contaOrigem.getStatus() != StatusConta.BLOQUEADA) {
            contaOrigem.setStatus(StatusConta.BLOQUEADA);
            repositorioDeContas.salvar(contaOrigem);
            if (notificacaoControl != null) {
                notificacaoControl.notificarBloqueioPorFraude(contaOrigem.getUsuarioId());
            }
        }
    }

    private void validarLimiteNoturno(Double valor, LocalTime horario) {
        boolean horarioNoturno = !horario.isBefore(INICIO_HORARIO_NOTURNO)
                || horario.isBefore(FIM_HORARIO_NOTURNO);
        if (horarioNoturno && valor != null && valor > LIMITE_TRANSFERENCIA_NOTURNA) {
            throw new IllegalArgumentException(
                    "Transferências acima de R$ 2.000,00 não são permitidas entre 21:00 e 06:00.");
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

    public boolean estornarTransacaoPix(UUID transacaoId, String motivo, UUID usuarioSolicitanteId) {
        if (transacaoId == null) {
            throw new IllegalArgumentException("ID da transação não pode ser nulo.");
        }
        if (repositorioDeTransacoes == null) {
            throw new IllegalStateException("Repositório de transações não foi inicializado.");
        }

        TransacaoPix transacao = repositorioDeTransacoes.buscarPorId(transacaoId);
        if (transacao == null) {
            throw new IllegalArgumentException("Transação não encontrada.");
        }

        ContaBancaria destino = transacao.getDestino();
        if (usuarioSolicitanteId == null || destino == null
                || !usuarioSolicitanteId.equals(destino.getUsuarioId())) {
            throw new SecurityException("Somente o usuário que recebeu o Pix pode solicitar o estorno.");
        }

        if (transacao.getStatus() != StatusTransacao.CONCLUIDA) {
            throw new IllegalStateException("Apenas transações concluídas podem ser estornadas.");
        }

        ContaBancaria origem = transacao.getOrigem();
        if (origem == null || destino == null) {
            throw new IllegalStateException("Contas associadas à transação não foram encontradas.");
        }

        if (destino.getSaldo() < transacao.getValor()) {
            throw new IllegalStateException("Saldo insuficiente na conta de destino para realizar o estorno.");
        }

        destino.debitar(transacao.getValor());
        origem.creditar(transacao.getValor());

        boolean estornou = transacao.estornar(motivo);
        if (estornou) {
            if (repositorioDeContas != null) {
                repositorioDeContas.salvar(destino);
                repositorioDeContas.salvar(origem);
            }
            repositorioDeTransacoes.salvar(transacao);

            if (notificacaoControl != null) {
                notificacaoControl.notificarUsuarioSobreTransacao(origem.getUsuarioId(), transacao);
                notificacaoControl.notificarUsuarioSobreTransacao(destino.getUsuarioId(), transacao);
            }
        }

        return estornou;
    }

    public List<TransacaoPix> listarTodasTransacoes() {
        if (repositorioDeTransacoes == null) {
            return new ArrayList<>();
        }
        List<TransacaoPix> todas = new ArrayList<>();
        todas.addAll(repositorioDeTransacoes.buscarPorStatus(StatusTransacao.PENDENTE));
        todas.addAll(repositorioDeTransacoes.buscarPorStatus(StatusTransacao.CONCLUIDA));
        todas.addAll(repositorioDeTransacoes.buscarPorStatus(StatusTransacao.CANCELADA));
        todas.addAll(repositorioDeTransacoes.buscarPorStatus(StatusTransacao.ESTORNADA));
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