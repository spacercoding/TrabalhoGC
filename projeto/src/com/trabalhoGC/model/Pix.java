import java.util.Random;

public class ReciboPix {

    private float valor;
    private String chave;
    private String tipo;
    private String remetente;
    private String destinatario;

    public ReciboPix(float valor, String chave, String tipo, String remetente, String destinatario) {

        this.valor = valor;
        this.chave = chave;
        this.tipo = tipo;
        this.remetente = remetente;
        this.destinatario = destinatario;

    }

 //getters e setters

    public void setValor(float valor) {
        this.valor = valor;
    }
    public void setChave(String nome) {
        this.chave = nome;
    }
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    public void setRemetente(String remetente) {
        this.remetente = remetente;
    }
    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    //public void set() {this. = ;}

    public float getValor() {
        return valor;
    }
    public String getChave() {
        return chave;
    }
    public String getTipo() {
        return tipo;
    }
    public String getRemetente() {
        return remetente;
    }
    public String getDestinatario() {
        return destinatario;
    }

    //public String get() {return ;}



        if (chaveASerValidada.equals(getChave())) {
            return true;
        }
        
        return false;
    }

    @Override
    public String toString() {
        String output;

        output = "Valor da transação: " + getValor() + "\nChave: " + getChave() + "\nTipo de chave: " + getTipo() + "\nDe: " + getRemetente() + "\nPara: " + getDestinatario();

        return output;
    }

}