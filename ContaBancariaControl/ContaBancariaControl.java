import java.util.UUID;

public class ContaBancariaControl {
    private final ContaBancariaRepository contaRepository;
    private final UsuarioRepository usuarioRepository;

    ContaBancariaControl(ContaBancariaRepository contaRepository, UsuarioRepository usuarioRepository) {
        this.contaRepository = contaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ContaBancaria atualizarDadosConta(UUID contaId, String numero, String agencia) {
        if (numero == null || numero.isBlank() || agencia == null || agencia.isBlank()) {
            // Tratamento de erro
        }

        ContaBancaria conta = contaRepository.buscarPorId(contaId);

        conta.setAgencia(agencia);
        conta.setNumero(numero);
        conta.setId(UUID.randomUUID());

        contaRepository.salvar(conta);
    }
}