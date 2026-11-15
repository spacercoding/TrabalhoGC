package com.trabalhogc.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.trabalhogc.model.Contato;
import com.trabalhogc.model.TipoChavePix;
import com.trabalhogc.model.Usuario;
import com.trabalhogc.reps.ContatoRepository;
import com.trabalhogc.reps.ContatoRepositoryInMemory;
import com.trabalhogc.reps.UsuarioRepository;
import com.trabalhogc.reps.UsuarioRepositoryInMemory;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ContatoControlTest {

    private ContatoRepository contatoRepository;
    private UsuarioRepository usuarioRepository;
    private ContatoControl contatoControl;

    private Usuario usuario1;
    private Usuario usuario2;

    @BeforeEach
    void setUp() {
        contatoRepository = new ContatoRepositoryInMemory();
        usuarioRepository = new UsuarioRepositoryInMemory();
        contatoControl = new ContatoControl(contatoRepository, usuarioRepository);

        usuario1 = new Usuario("Maria Silva", "11122233344", "maria@email.com", "(11) 91111-2222", "123456");
        usuario1.setId(UUID.randomUUID());
        usuarioRepository.salvar(usuario1);

        usuario2 = new Usuario("João Souza", "55566677788", "joao@email.com", "(11) 93333-4444", "123456");
        usuario2.setId(UUID.randomUUID());
        usuarioRepository.salvar(usuario2);
    }

    @Test
    void deveAdicionarContatoComSucesso() {
        Contato contato = contatoControl.adicionarContato(
                usuario1.getId(),
                "Carlos",
                "carlos@email.com",
                TipoChavePix.EMAIL
        );

        assertNotNull(contato);
        assertNotNull(contato.getId());
        assertEquals("Carlos", contato.getNome());
        assertEquals("carlos@email.com", contato.getChavePix());
        assertEquals(TipoChavePix.EMAIL, contato.getTipoChave());
        assertEquals(usuario1.getId(), contato.getUsuarioId());
    }

    @Test
    void naoDeveAdicionarContatoComNomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> {
            contatoControl.adicionarContato(usuario1.getId(), "   ", "chave@pix.com", TipoChavePix.EMAIL);
        });
    }

    @Test
    void naoDeveAdicionarContatoComChaveVazia() {
        assertThrows(IllegalArgumentException.class, () -> {
            contatoControl.adicionarContato(usuario1.getId(), "Carlos", "   ", TipoChavePix.EMAIL);
        });
    }

    @Test
    void naoDeveAdicionarContatoParaUsuarioInexistente() {
        UUID idInexistente = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> {
            contatoControl.adicionarContato(idInexistente, "Carlos", "carlos@email.com", TipoChavePix.EMAIL);
        });
    }

    @Test
    void naoDeveAdicionarContatoDuplicadoParaMesmoUsuario() {
        contatoControl.adicionarContato(usuario1.getId(), "Carlos", "carlos@email.com", TipoChavePix.EMAIL);

        assertThrows(IllegalArgumentException.class, () -> {
            contatoControl.adicionarContato(usuario1.getId(), "Carlos Amigo", "carlos@email.com", TipoChavePix.EMAIL);
        });
    }

    @Test
    void deveListarContatosDoUsuario() {
        contatoControl.adicionarContato(usuario1.getId(), "Beto", "beto@email.com", TipoChavePix.EMAIL);
        contatoControl.adicionarContato(usuario1.getId(), "Alice", "alice@email.com", TipoChavePix.EMAIL);
        contatoControl.adicionarContato(usuario2.getId(), "Outro", "outro@email.com", TipoChavePix.EMAIL);

        List<Contato> contatosUsuario1 = contatoControl.listarContatosDoUsuario(usuario1.getId());
        assertEquals(2, contatosUsuario1.size());
        assertEquals("Alice", contatosUsuario1.get(0).getNome());
        assertEquals("Beto", contatosUsuario1.get(1).getNome());
    }

    @Test
    void deveRemoverContatoComSucesso() {
        Contato contato = contatoControl.adicionarContato(usuario1.getId(), "Carlos", "carlos@email.com", TipoChavePix.EMAIL);

        boolean removido = contatoControl.removerContato(usuario1.getId(), contato.getId());
        assertTrue(removido);

        List<Contato> contatos = contatoControl.listarContatosDoUsuario(usuario1.getId());
        assertTrue(contatos.isEmpty());
    }

    @Test
    void naoDeveRemoverContatoDeOutroUsuario() {
        Contato contato = contatoControl.adicionarContato(usuario1.getId(), "Carlos", "carlos@email.com", TipoChavePix.EMAIL);

        assertThrows(IllegalArgumentException.class, () -> {
            contatoControl.removerContato(usuario2.getId(), contato.getId());
        });
    }
}
