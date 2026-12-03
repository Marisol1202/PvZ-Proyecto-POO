package PvZ;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

// Desde aqui arranca el juego, creo la ventana con JFrame y le agrego Juego.
// Uso invokeLater para que Swing abra la ventana en el lugar donde maneja los eventos de la interfaz.
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Plantas vs Zombies");
            Juego juego = new Juego();
            ventana.add(juego);
            ventana.pack();
            ventana.setResizable(false);
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
            juego.iniciar();
        });
    }
}
