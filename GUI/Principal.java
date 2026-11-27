import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Inicia o World of Zuul com a interface grafica.
 * @author Luiz Merschmann
 */
public class Principal {

    /**
     * Nao e instanciada: serve so para guardar o main.
     */
    private Principal() {
    }

    /**
     * Abre a janela do jogo. Se o arquivo da casa tiver algum problema,
     * mostra o erro em uma caixa de dialogo e encerra.
     * @param args nao usados.
     */
    public static void main(String[] args) {
        // a janela e criada na thread da interface, como o Swing recomenda
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    Simulacao simulacao = new Simulacao();
                    simulacao.iniciar();
                } catch (ArquivoCasaException e) {
                    JOptionPane.showMessageDialog(null,
                        "Não foi possível carregar a casa:\n" + e.getMessage(),
                        "World of Zuul", JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            }
        });
    }
}
