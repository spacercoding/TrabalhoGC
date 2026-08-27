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
        return this.id;
    }


    public String getNome() {
        return this.nome;
    }


    public String getDocumento() {
        return this.documento;
    }


    public String getEmail() {
        return this.email;
    }

    public String getTelefone() {
        return this.telefone;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
}