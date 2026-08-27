import java.util.UUID;

public interface ContaBancariaRepository {
    ContaBancaria salvar(ContaBancaria conta);

    ContaBancaria buscarPorId(UUID id);
    
    void deletar(UUID id);
}
