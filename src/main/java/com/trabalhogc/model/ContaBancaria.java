package com.trabalhogc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tb_conta_bancaria")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ContaBancaria {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "numero", nullable = false)
    private String numero;

    @Column(name = "agencia", nullable = false)
    private String agencia;

    @Column(name = "saldo", nullable = false)
    private Double saldo;

    @Column(name = "limite_diario")
    private Double limiteDiario = 2500.0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusConta status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "contas"})
    private Usuario usuario;

    @Column(name = "usuario_id", insertable = false, updatable = false)
    private UUID usuarioId;

    @Column(name = "chave_pix")
    private String chavePix;

    @OneToMany(mappedBy = "contaBancaria", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "contaBancaria"})
    private List<ChavePix> chavesPix = new ArrayList<>();

    public ContaBancaria() {
        this.saldo = 0.0;
        this.limiteDiario = 2500.0;
        this.status = StatusConta.ATIVA;
    }

    public ContaBancaria(UUID usuarioId, String agencia, String numero, String chavePix) {
        this.usuarioId = usuarioId;
        this.agencia = agencia;
        this.numero = numero;
        this.chavePix = chavePix;
        this.saldo = 0.0;
        this.limiteDiario = 2500.0;
        this.status = StatusConta.ATIVA;
    }

    public ContaBancaria(Usuario usuario, String agencia, String numero, String chavePix) {
        this.usuario = usuario;
        this.usuarioId = usuario != null ? usuario.getId() : null;
        this.agencia = agencia;
        this.numero = numero;
        this.chavePix = chavePix;
        this.saldo = 0.0;
        this.limiteDiario = 2500.0;
        this.status = StatusConta.ATIVA;
    }

    public void creditar(Double valor) {
        if (valor != null && valor > 0) {
            Double novoSaldo = getSaldo() + valor;
            setSaldo(novoSaldo);
        } else {
            throw new IllegalArgumentException("Valor inválido. Tente novamente");
        }
    }

    public void debitar(Double valor) {
        if (valor != null && valor > 0 && getSaldo() >= valor) {
            Double novoSaldo = getSaldo() - valor;
            setSaldo(novoSaldo);
        } else {
            throw new IllegalArgumentException("Valor inválido. Tente novamente");
        }
    }

    public UUID getId() {
        return this.id;
    }

    public String getNumero() {
        return this.numero;
    }

    public String getAgencia() {
        return this.agencia;
    }

    public Double getSaldo() {
        return this.saldo;
    }

    public Double getLimiteDiario() {
        return this.limiteDiario == null ? 2500.0 : this.limiteDiario;
    }

    public void setLimiteDiario(Double limiteDiario) {
        this.limiteDiario = limiteDiario;
    }

    public StatusConta getStatus() {
        return this.status;
    }

    public void setStatus(StatusConta status) {
        this.status = status;
    }

    public Usuario getUsuario() {
        return this.usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        if (usuario != null) {
            this.usuarioId = usuario.getId();
        }
    }

    public UUID getUsuarioId() {
        if (this.usuario != null) {
            return this.usuario.getId();
        }
        return this.usuarioId;
    }

    public String getChavePix() {
        return chavePix;
    }

    public List<ChavePix> getChavesPix() {
        return chavesPix;
    }

    public void setChavesPix(List<ChavePix> chavesPix) {
        this.chavesPix = chavesPix;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public void setAgencia(String agencia) {
        this.agencia = agencia;
    }

    public void setChavePix(String chavePix) {
        this.chavePix = chavePix;
    }

    public void setSaldo(Double saldo) {
        this.saldo = saldo;
    }
}