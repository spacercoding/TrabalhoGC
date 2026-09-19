package com.trabalhogc.controllers;

import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.UsuarioRepository;
import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.Usuario;
import java.util.UUID;

public class ContaBancariaControl {
    private final ContaBancariaRepository contaRepository;
    private final UsuarioRepository usuarioRepository;

    public ContaBancariaControl(ContaBancariaRepository contaRepository, UsuarioRepository usuarioRepository) {
        this.contaRepository = contaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ContaBancaria criarContaBancaria(UUID usuarioId, String agencia, String numero, String chavePix) {
        if (agencia == null || agencia.isBlank() || numero == null || numero.isBlank() || chavePix == null || chavePix.isBlank()) {
            throw new IllegalArgumentException("Dados Invalidos são obrigatórios.");
        }

        Usuario usuario = usuarioRepository.buscarPorId(usuarioId);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não encontrado. Não é possível criar a conta.");
        }

        ContaBancaria novaConta = new ContaBancaria(usuarioId, agencia, numero, chavePix);
        return contaRepository.salvar(novaConta);
    }

        public boolean removerContaBancaria(UUID contaId) {
        ContaBancaria conta = contaRepository.buscarPorId(contaId);
        
        if (conta == null) {
            return false;
        }

        if (conta.getSaldo() > 0) {
            throw new IllegalStateException("Não é possível remover uma conta com saldo positivo.");
        }

        contaRepository.deletar(contaId);
        return true;
    }

    public ContaBancaria atualizarDadosConta(UUID contaId, String numero, String agencia) {
        if (numero == null || numero.isBlank() || agencia == null || agencia.isBlank()) {
            throw new IllegalArgumentException("Dados inválidos. Tente novamente");

        }

        ContaBancaria conta = contaRepository.buscarPorId(contaId);

        conta.setAgencia(agencia);
        conta.setNumero(numero);

        contaRepository.salvar(conta);
        return conta;
    }

    public ContaBancaria buscarContaBancaria(UUID contaId) {
        return contaRepository.buscarPorId(contaId);
    }
}
