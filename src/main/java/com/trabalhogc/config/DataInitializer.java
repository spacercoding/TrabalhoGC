package com.trabalhogc.config;

import com.trabalhogc.controllers.ContaBancariaControl;
import com.trabalhogc.controllers.PixControl;
import com.trabalhogc.controllers.UsuarioControl;
import com.trabalhogc.model.ContaBancaria;
import com.trabalhogc.model.TipoChavePix;
import com.trabalhogc.model.TransacaoPix;
import com.trabalhogc.model.Usuario;
import com.trabalhogc.reps.ContaBancariaRepository;
import com.trabalhogc.reps.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ContaBancariaRepository contaRepository;
    private final UsuarioControl usuarioControl;
    private final ContaBancariaControl contaControl;
    private final PixControl pixControl;
    private final DataSource dataSource;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           ContaBancariaRepository contaRepository,
                           UsuarioControl usuarioControl,
                           ContaBancariaControl contaControl,
                           PixControl pixControl,
                           DataSource dataSource) {
        this.usuarioRepository = usuarioRepository;
        this.contaRepository = contaRepository;
        this.usuarioControl = usuarioControl;
        this.contaControl = contaControl;
        this.pixControl = pixControl;
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        if (dataSource != null) {
            try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE tb_transacao_pix DROP CONSTRAINT IF EXISTS tb_transacao_pix_status_check");
            } catch (Exception ignored) {
            }
        }

        if (usuarioRepository.listarTodos().isEmpty()) {
            // Criar Usuário 1
            Usuario u1 = usuarioControl.cadastrarUsuario("Ana Silva", "11144477735", "ana.silva@email.com", "(11) 98765-4321", "123456");
            ContaBancaria c1 = contaControl.criarContaBancaria(u1.getId(), "0001", "10020-1");
            c1.creditar(5000.0);
            contaRepository.salvar(c1);
            pixControl.associarChave("ana.silva@email.com", TipoChavePix.EMAIL, c1.getId());

            // Criar Usuário 2
            Usuario u2 = usuarioControl.cadastrarUsuario("Bruno Santos", "22255588846", "bruno.santos@email.com", "(21) 99887-7665", "123456");
            ContaBancaria c2 = contaControl.criarContaBancaria(u2.getId(), "0001", "20030-2");
            c2.creditar(2500.0);
            contaRepository.salvar(c2);
            pixControl.associarChave("bruno.santos@email.com", TipoChavePix.EMAIL, c2.getId());

            // Criar uma transação pendente para demonstração
            pixControl.iniciarTransferencia(c1, "bruno.santos@email.com", 350.0);
        } else {
            for (Usuario usuario : usuarioRepository.listarTodos()) {
                if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
                    usuario.setSenha("123456");
                    usuarioRepository.salvar(usuario);
                }
            }

            // Se as contas já existem mas estão com saldo zerado, define saldo inicial
            for (ContaBancaria conta : contaRepository.listarTodas()) {
                if (conta.getSaldo() == null || conta.getSaldo() <= 0.0) {
                    conta.creditar(5000.0);
                    contaRepository.salvar(conta);
                }
            }
        }
    }
}
