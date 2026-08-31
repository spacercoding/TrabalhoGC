package com.trabalhogc.model;

import java.util.UUID;

public class ContaBancaria {
    private UUID id;
    private String numero;
    private String agencia;
    private Double saldo;
    private UUID usuarioId;
    private String chavePix;


    public ContaBancaria(UUID usuarioId, String agencia, String numero, String chavePix) {
        this.id = UUID.randomUUID();
        this.usuarioId = usuarioId;
        this.agencia = agencia;
        this.numero = numero;
        this.chavePix = chavePix;
        this.saldo = 0.0;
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


    public UUID getUsuarioId() {
        return this.usuarioId;
    }

    public String getChavePix() {
        return chavePix;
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