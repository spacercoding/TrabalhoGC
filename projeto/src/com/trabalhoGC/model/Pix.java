import java.util.Random;

public class Pix {

    float valor;
    String chave;
    String tipo;
    String remetente;
    String destinatario;

    public Pix(float valor, String chave, String tipo, String remetente, String destinatario) {

        this.valor = valor;
        this.chave = chave;
        this.tipo = tipo;
        this.remetente = remetente;
        this.destinatario = destinatario;

    }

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

    public void gerarChaveAleatoria() {
        Random gerador = new Random();
        String chaveGerada = "";
        int numGerado;

        while (true) {
            numGerado = gerador.nextInt(33, 126);

            if (numGerado == 34 || numGerado == 94 || numGerado == 96){
                continue;
            }

            chaveGerada += Integer.toString(numGerado);

            if (chaveGerada.length() == 16) {
                break;
            }
        }

        setChave(chaveGerada);
    }

    @Override
    public String toString() {
        String output;

        output = "Valor da transação: " + getValor() + "\nChave: " + getChave() + "\nTipo de chave: " + getTipo() + "\nDe: " + getRemetente() + "\nPara: " + getDestinatario();

        return output;
    }

}