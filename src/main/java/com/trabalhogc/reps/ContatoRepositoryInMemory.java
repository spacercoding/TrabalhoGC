package com.trabalhogc.reps;

import com.trabalhogc.model.Contato;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class ContatoRepositoryInMemory implements ContatoRepository {
    private final Map<UUID, Contato> contatos = new HashMap<>();

    @Override
    public Contato salvar(Contato contato) {
        if (contato == null) {
            throw new IllegalArgumentException("Contato não pode ser nulo.");
        }
        if (contato.getId() == null) {
            contato.setId(UUID.randomUUID());
        }
        contatos.put(contato.getId(), contato);
        return contato;
    }

    @Override
    public Contato buscarPorId(UUID id) {
        return contatos.get(id);
    }

    @Override
    public List<Contato> listarPorUsuario(UUID usuarioId) {
        if (usuarioId == null) {
            return new ArrayList<>();
        }
        return contatos.values().stream()
                .filter(c -> usuarioId.equals(c.getUsuarioId()))
                .sorted((c1, c2) -> c1.getNome().compareToIgnoreCase(c2.getNome()))
                .collect(Collectors.toList());
    }

    @Override
    public Contato buscarPorUsuarioEChave(UUID usuarioId, String chavePix) {
        if (usuarioId == null || chavePix == null) {
            return null;
        }
        return contatos.values().stream()
                .filter(c -> usuarioId.equals(c.getUsuarioId()) && chavePix.trim().equalsIgnoreCase(c.getChavePix().trim()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void deletar(UUID id) {
        contatos.remove(id);
    }
}
