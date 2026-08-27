import java.util.UUID;

public class Usuario {
    private UUID id;
    private String nome;
    private String documento;
    private String email;
    private String telefone;

    public Usuario(String nome, String documento, String email, String telefone) {
        this.id = UUID.randomUUID();
        this.nome = nome;
        this.documento = documento;
        this.email = email;
        this.telefone = telefone;
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDocumento() {
        return documento;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }
}
