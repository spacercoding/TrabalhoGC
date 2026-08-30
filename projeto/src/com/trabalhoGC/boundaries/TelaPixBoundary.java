import java.util.Scanner;

public class TelaPixBoundary {
    private final PixControl PixControl;
    private final Scanner scanner;

    public TelaPixBoundary(ReciboPix pix) {
        this.PixControl = new PixControl();
        this.scanner = new Scanner(System.in);
    }

    public void exibirMenuPix() {

        while(true) {
        System.out.println("Selecione uma opção:" +
        
        "1: Fazer uma transferência." +
        "2: Checkar histórico de transferências" +
        "3: Ver dados atrelados as minhas tranferências"
        
        
        );

    }
    }

}
