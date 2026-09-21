package com.trabalhogc.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class TransacaoPix {
    private UUID id;
    private ContaBancaria origem;
    private ContaBancaria destino;
    private Double valor;
    private LocalDateTime dataHora;
    private StatusTransacao status;

    public TransacaoPix(ContaBancaria origem, ContaBancaria destino, Double valor) {
        if (origem == null) {
            throw new IllegalArgumentException("Conta de origem não pode ser nula.");
        }
        if (destino == null) {
            throw new IllegalArgumentException("Conta de destino não pode ser nula.");
        }
        if (valor == null || valor <= 0) {
            throw new IllegalArgumentException("Valor da transação deve ser positivo.");
        }

        this.id = UUID.randomUUID();
        this.origem = origem;
        this.destino = destino;
        this.valor = valor;
        this.dataHora = LocalDateTime.now();
        this.status = StatusTransacao.PENDENTE;
    }

    /**
     * Regra de negócio da entidade: apenas transações com status PENDENTE podem ser canceladas.
     * Protege as invariantes de estado da transação, evitando vazamento de regra de negócio.
     *
     * @return true se a transação foi cancelada com sucesso; false caso contrário.
     */
    public boolean cancelar() {
        if (this.status != StatusTransacao.PENDENTE) {
            return false;
        }
        this.status = StatusTransacao.CANCELADA;
        return true;
    }

    public UUID getId() {
        return id;
    }

    public ContaBancaria getOrigem() {
        return origem;
    }

    public ContaBancaria getDestino() {
        return destino;
    }

    public Double getValor() {
        return valor;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public StatusTransacao getStatus() {
        return status;
    }

    public void setStatus(StatusTransacao status) {
        this.status = status;
    }
}
