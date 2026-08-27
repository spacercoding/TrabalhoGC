import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ContaBancariaRepositoryInMemory implements ContaBancariaRepository {
    private final Map<UUID, ContaBancaria> bancoEmMemoria = new HashMap<>();

    @Override
    public ContaBancaria salvar(ContaBancaria conta) {
        bancoEmMemoria.put(conta.getId(), conta);
        return conta;
    }

    @Override
    public ContaBancaria buscarPorId(UUID id) {
        return bancoEmMemoria.get(id);
    }

    @Override
    public void deletar(UUID id) {
        bancoEmMemoria.remove(id);
    }
}