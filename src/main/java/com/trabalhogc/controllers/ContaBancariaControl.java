package com.trabalhogc.controllers;

import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.StatusConta;
import com.trabalhogc.model.Usuario;
import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.UsuarioRepository;
import java.util.UUID;

public class ContaBancariaControl {
    public static final double LIMITE_DIARIO_MAXIMO = 2500.0;

    private final ContaBancariaRepository contaRepository;
    private final UsuarioRepository usuarioRepository;

    public ContaBancariaControl(ContaBancariaRepository contaRepository, UsuarioRepository usuarioRepository) {
        this.contaRepository = contaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ContaBancaria criarContaBancaria(UUID usuarioId, String agencia, String numero) {
        if (agencia == null || agencia.isBlank() || numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("Agência e número são obrigatórios.");
        }

        Usuario usuario = usuarioRepository.buscarPorId(usuarioId);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não encontrado. Não é possível criar a conta.");
        }

        ContaBancaria novaConta = new ContaBancaria(usuario, agencia, numero, null);
        return contaRepository.salvar(novaConta);
    }

    public ContaBancaria criarContaBancaria(UUID usuarioId, String agencia, String numero, String chavePix) {
        if (agencia == null || agencia.isBlank() || numero == null || numero.isBlank() || chavePix == null || chavePix.isBlank()) {
            throw new IllegalArgumentException("Dados inválidos são obrigatórios.");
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

    public ContaBancaria atualizarDadosConta(UUID contaId, ContaBancaria dados) {
        if (dados == null) {
            throw new IllegalArgumentException("Dados não podem ser nulos.");
        }
        ContaBancaria conta = contaRepository.buscarPorId(contaId);
        if (conta == null) {
            throw new IllegalArgumentException("Conta não encontrada.");
        }

        if (dados.getNumero() != null && !dados.getNumero().isBlank()) {
            conta.setNumero(dados.getNumero());
        }
        if (dados.getAgencia() != null && !dados.getAgencia().isBlank()) {
            conta.setAgencia(dados.getAgencia());
        }
        if (dados.getStatus() != null) {
            conta.setStatus(dados.getStatus());
        }

        contaRepository.salvar(conta);
        return conta;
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

    public Double consultarSaldo(UUID contaId) {
        ContaBancaria conta = contaRepository.buscarPorId(contaId);
        if(conta == null) {
            throw new IllegalArgumentException("Conta não encontrada");
        }
        return conta.getSaldo();
    }

    public ContaBancaria creditar(UUID contaId, Double valor) {
        if (valor == null || valor <= 0) {
            throw new IllegalArgumentException("Valor do crédito deve ser positivo.");
        }
        ContaBancaria conta = contaRepository.buscarPorId(contaId);
        if (conta == null) {
            throw new IllegalArgumentException("Conta não encontrada.");
        }
        conta.creditar(valor);
        contaRepository.salvar(conta);
        return conta;
    }

    public ContaBancaria debitar(UUID contaId, Double valor) {
        if (valor == null || valor <= 0) {
            throw new IllegalArgumentException("Valor do débito deve ser positivo.");
        }
        ContaBancaria conta = contaRepository.buscarPorId(contaId);
        if (conta == null) {
            throw new IllegalArgumentException("Conta não encontrada.");
        }
        conta.debitar(valor);
        contaRepository.salvar(conta);
        return conta;
    }

    public double obterLimiteDiario(UUID contaId) {
        ContaBancaria conta = contaRepository.buscarPorId(contaId);
        if (conta == null) {
            throw new IllegalArgumentException("Conta não encontrada.");
        }
        return conta.getLimiteDiario();
    }

    public double definirLimiteDiario(UUID contaId, Double limite) {
        if (limite == null || limite <= 0) {
            throw new IllegalArgumentException("O limite diário deve ser maior que zero.");
        }
        if (limite > LIMITE_DIARIO_MAXIMO) {
            throw new IllegalArgumentException("O limite diário não pode ser maior que R$ 2500.");
        }
        ContaBancaria conta = contaRepository.buscarPorId(contaId);
        if (conta == null) {
            throw new IllegalArgumentException("Conta não encontrada.");
        }
        conta.setLimiteDiario(limite);
        contaRepository.salvar(conta);
        return limite;
    }

    public boolean bloquearContaPorFraude(UUID contaId) {
        ContaBancaria conta = contaRepository.buscarPorId(contaId);
        if (conta == null) {
            return false;
        }
        
        conta.setStatus(StatusConta.BLOQUEADA);
        contaRepository.salvar(conta);
        return true;
    }

    public ContaBancaria buscarContaBancaria(UUID contaId) {
        return contaRepository.buscarPorId(contaId);
    }
}
