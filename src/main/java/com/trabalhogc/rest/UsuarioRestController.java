package com.trabalhogc.rest;

import io.micrometer.core.instrument.MeterRegistry;

import com.trabalhogc.controllers.UsuarioControl;
import com.trabalhogc.controllers.HistoricoAtividadeControl;
import com.trabalhogc.model.Usuario;
import com.trabalhogc.reps.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioRestController {

    private final UsuarioControl usuarioControl;
    private final UsuarioRepository usuarioRepository;
    private final HistoricoAtividadeControl historicoControl;

    @Autowired(required = false)
    private MeterRegistry meterRegistry;

    @Autowired
    public UsuarioRestController(UsuarioControl usuarioControl, UsuarioRepository usuarioRepository,
            HistoricoAtividadeControl historicoControl) {
        this.usuarioControl = usuarioControl;
        this.usuarioRepository = usuarioRepository;
        this.historicoControl = historicoControl;
    }

    public UsuarioRestController(UsuarioControl usuarioControl, UsuarioRepository usuarioRepository) {
        this(usuarioControl, usuarioRepository, null);
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(usuarioRepository.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable UUID id) {
        try {
            Usuario u = usuarioRepository.buscarPorId(id);
            return ResponseEntity.ok(u);
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Map<String, String> payload) {
        try {
            String nome = payload.get("nome");
            String documento = payload.get("documento");
            String email = payload.get("email");
            String telefone = payload.get("telefone");
            String senha = payload.get("senha");

            Usuario novo = usuarioControl.cadastrarUsuario(nome, documento, email, telefone, senha);
            if (meterRegistry != null) {
                meterRegistry.counter("usuarios_cadastrados_total").increment();
            }
            registrarAtividade(novo.getId(), "CADASTRO", "Cadastro de usuário realizado.");
            return ResponseEntity.ok(novo);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload, HttpSession session) {
        String email = payload.get("email");
        String senha = payload.get("senha");
        Usuario usuario = usuarioRepository.buscarPorEmail(email);

        if (usuario == null || usuario.getSenha() == null || !usuario.getSenha().equals(senha)) {
            if (usuario != null) {
                registrarAtividade(usuario.getId(), "LOGIN_FALHOU", "Tentativa de login não autorizada.");
            }
            return ResponseEntity.status(401).body(Map.of("erro", "Email ou senha incorretos"));
        }
        session.setAttribute("usuarioAutenticadoId", usuario.getId());
        registrarAtividade(usuario.getId(), "LOGIN", "Login realizado com sucesso.");
        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("sucesso", true));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable UUID id, @RequestBody Map<String, String> payload) {
        try {
            Usuario dados = new Usuario();
            dados.setNome(payload.get("nome"));
            dados.setDocumento(payload.get("documento"));
            dados.setEmail(payload.get("email"));
            dados.setTelefone(payload.get("telefone"));

            Usuario atualizado = usuarioControl.atualizarDadosUsuario(id, dados);
            registrarAtividade(id, "DADOS_ATUALIZADOS", "Dados cadastrais atualizados.");
            return ResponseEntity.ok(atualizado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/senha")
    public ResponseEntity<?> alterarSenha(@PathVariable UUID id, @RequestBody Map<String, String> payload) {
        try {
            usuarioControl.alterarSenha(id, payload.get("senhaAtual"), payload.get("novaSenha"));
            registrarAtividade(id, "SENHA_ALTERADA", "Senha alterada com sucesso.");
            return ResponseEntity.ok(Map.of("sucesso", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> remover(@PathVariable UUID id) {
        try {
            boolean removido = usuarioControl.removerUsuario(id);
            return ResponseEntity.ok(Map.of("sucesso", removido));
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Erro ao excluir conta";
            return ResponseEntity.badRequest().body(Map.of("erro", msg));
        }
    }

    private void registrarAtividade(UUID usuarioId, String tipo, String descricao) {
        if (historicoControl != null) {
            historicoControl.registrar(usuarioId, tipo, descricao);
        }
    }
}
