import java.util.Random;

public class Pix {

    private float valor;
    private String chave;
    private String tipo;
    private String remetente;
    private String destinatario;

    public Pix(float valor, String chave, String tipo, String remetente, String destinatario) {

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

    public void transferirValor(ContaBancaria contaOrigem, ContaBancaria contaDestino, float quantidade) {
        if (this.chave == null || this.chave.isBlank()) {
            throw new IllegalArgumentException("Chave Pix não pode ser nula ou vazia.");
        }
        if (contaOrigem == null) {
            throw new IllegalArgumentException("Conta de origem não pode ser nula.");
        }
        if (contaDestino == null) {
            throw new IllegalArgumentException("Conta de destino não pode ser nula.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade a ser transferida deve ser maior que zero.");
        }
        if (contaOrigem.getSaldo() < quantidade) {
            throw new IllegalArgumentException("Saldo insuficiente na conta de origem.");
        }
        contaOrigem.debitar((double)quantidade);
        contaDestino.creditar((double)quantidade);
        this.valor = quantidade;
        this.remetente = contaOrigem.getNumero();
        this.destinatario = contaDestino.getNumero();
    }

    public void receberValor(ContaBancaria contaDestino, float quantidade) {
        if (this.chave == null || this.chave.isBlank()) {
            throw new IllegalStateException("Chave não pode ser nula ou vazia.");
        }
        if (contaDestino == null) {
            throw new IllegalArgumentException("Conta de destino não pode ser nula.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero.");
        }
        contaDestino.creditar((double)quantidade);
        this.valor = quantidade;
        this.destinatario = contaDestino.getNumero();
    }

    public boolean validarChave(String chaveASerValidada) {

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