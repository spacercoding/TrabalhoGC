package com.trabalhogc.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_chave_pix")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ChavePix {

    @Id
    @Column(name = "valor", nullable = false, unique = true)
    private String valor;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoChavePix tipo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "conta_id")
    @JsonIgnore
    private ContaBancaria contaBancaria;

    public ChavePix() {
    }

    public ChavePix(String valor, TipoChavePix tipo) {
        this.valor = valor;
        this.tipo = tipo;
    }

    public ChavePix(String valor, TipoChavePix tipo, ContaBancaria contaBancaria) {
        this.valor = valor;
        this.tipo = tipo;
        this.contaBancaria = contaBancaria;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    public TipoChavePix getTipo() {
        return tipo;
    }

    public void setTipo(TipoChavePix tipo) {
        this.tipo = tipo;
    }

    @JsonIgnore
    public ContaBancaria getContaBancaria() {
        return contaBancaria;
    }

    public void setContaBancaria(ContaBancaria contaBancaria) {
        this.contaBancaria = contaBancaria;
    }
}
