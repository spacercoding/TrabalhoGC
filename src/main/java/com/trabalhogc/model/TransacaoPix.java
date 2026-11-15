package com.trabalhogc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Entity
@Table(name = "tb_transacao_pix")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class TransacaoPix {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_origem_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "chavesPix", "usuario"})
    private ContaBancaria origem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_destino_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "chavesPix", "usuario"})
    private ContaBancaria destino;

    @Column(name = "valor", nullable = false)
    private Double valor;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(name = "data_agendamento")
    private LocalDateTime dataAgendamento;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusTransacao status;

    @Column(name = "motivo_estorno")
    private String motivoEstorno;

    @Column(name = "data_estorno")
    private LocalDateTime dataEstorno;

    public TransacaoPix() {
    }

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

        this.origem = origem;
        this.destino = destino;
        this.valor = valor;
        this.dataHora = LocalDateTime.now(ZoneId.of("America/Sao_Paulo"));
        this.status = StatusTransacao.PENDENTE;
    }

    public boolean cancelar() {
        if (this.status != StatusTransacao.PENDENTE) {
            return false;
        }
        this.status = StatusTransacao.CANCELADA;
        return true;
    }

    public boolean estornar(String motivo) {
        if (this.status != StatusTransacao.CONCLUIDA) {
            return false;
        }
        this.status = StatusTransacao.ESTORNADA;
        this.motivoEstorno = (motivo != null && !motivo.isBlank()) ? motivo : "Transação indevida";
        this.dataEstorno = LocalDateTime.now();
        return true;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ContaBancaria getOrigem() {
        return origem;
    }

    public void setOrigem(ContaBancaria origem) {
        this.origem = origem;
    }

    public ContaBancaria getDestino() {
        return destino;
    }

    public void setDestino(ContaBancaria destino) {
        this.destino = destino;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public LocalDateTime getDataAgendamento() {
        return dataAgendamento;
    }

    public void setDataAgendamento(LocalDateTime dataAgendamento) {
        this.dataAgendamento = dataAgendamento;
    }

    public StatusTransacao getStatus() {
        return status;
    }

    public void setStatus(StatusTransacao status) {
        this.status = status;
    }

    public String getMotivoEstorno() {
        return motivoEstorno;
    }

    public void setMotivoEstorno(String motivoEstorno) {
        this.motivoEstorno = motivoEstorno;
    }

    public LocalDateTime getDataEstorno() {
        return dataEstorno;
    }

    public void setDataEstorno(LocalDateTime dataEstorno) {
        this.dataEstorno = dataEstorno;
    }
}
