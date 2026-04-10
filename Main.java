import view.TelaPrincipal;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Isso aqui é uma boa prática em Java.
        // Garante que a interface gráfica (Swing) rode na "Thread" correta dela,
        // evitando que a tela trave ou dê bugs estranhos.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                TelaPrincipal janela = new TelaPrincipal();
                janela.setVisible(true); // Exibe nossa tela!
            }
        });
    }
}
