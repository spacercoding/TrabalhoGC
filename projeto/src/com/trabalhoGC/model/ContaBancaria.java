import java.util.UUID;

public class ContaBancaria {
    private UUID id;
    private String numero;
    private String agencia;
    private Double saldo;
    private UUID usuarioId;

    public ContaBancaria(UUID usuarioId, String agencia, String numero) {
        this.id = UUID.randomUUID(); 
        this.usuarioId = usuarioId;
        this.agencia = agencia;
        this.numero = numero;
        this.saldo = 0.0;
    }

    public UUID getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public String getAgencia() {
        return agencia;
    }

    public Double getSaldo() {
        return saldo;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public void creditar(Double valor) {
        if (valor != null && valor > 0) {
            this.saldo += valor;
        } else {
            throw new IllegalArgumentException("O valor para crédito deve ser maior que zero.");
        }
    }

    public void debitar(Double valor) {
        if (valor != null && valor > 0 && this.saldo >= valor) {
            this.saldo -= valor;
        } else {
            throw new IllegalArgumentException("Saldo insuficiente ou valor inválido.");
        }
    }
}
