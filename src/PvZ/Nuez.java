package PvZ;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

// La nuez la uso para detener a los zombies mientras las otras plantas les disparan.
// Segun la vida que le queda uso una imagen diferente para que se vea cada vez mas rota.
public class Nuez extends Planta {

    public static final int COSTO = 50;
    public static final int RECARGA = 1200; // 20 segundos para volver a comprarla
    private static final int VIDA_MAX = 4000;
    private static final int MS_POR_TICK = 16;
    private static final int MS_POR_CUADRO = 30; // 30 milisegundos por imagen
    private static final int ALTO_SPRITE = 59;

    // Tengo tres animaciones de la nuez dependiendo de lo dañada que este.
    private static final Animacion[] ETAPAS = {
        new Animacion("Modern/Nut0", 33, 1.0), // Sin romper
        new Animacion("Modern/Nut1", 33, 1.0), // Medio rota
        new Animacion("Modern/Nut2", 33, 1.0) // Casi destruida
    };
    
    private static final Random RANDOM = new Random();

    private int tiempo = RANDOM.nextInt(3000); // Para que no se muevan todas al mismo tiempo

    // Llamo este metodo al iniciar para que ya esten cargadas las imagenes.
    public static void precargar() { }

    public Nuez(int fila, int columna) {
        super(fila, columna, VIDA_MAX, COSTO);
    }

    // 0 es entera, 1 es cuando ya perdio un tercio de vida y 2 cuando perdio dos tercios.
    public int getEtapa() {
        if (getVida() > VIDA_MAX - 1333) return 0;
        if (getVida() > VIDA_MAX - 2667) return 1;
        return 2;
    }

    @Override
    public void actualizar(Juego juego) {
        tiempo += juego.msPaso(); // Solo avanzo el tiempo de la animacion porque la nuez no dispara
    }

    @Override
    public void dibujar(Graphics2D g) {
        Animacion animacion = ETAPAS[getEtapa()];

        if (animacion.estaCargada()) {
            dibujarAnimacion(g, animacion, tiempo);
        } else {
            // Si no carga la imagen dibujo la nuez con figuras.
            int x = (int) getX(), y = (int) getY();
            g.setColor(new Color(160, 100, 40));
            g.fillOval(x + 13, y + 14, 46, 66);
            g.setColor(new Color(70, 40, 10));
            g.setStroke(new BasicStroke(2));
            if (getEtapa() >= 1) {
                g.drawLine(x + 24, y + 22, x + 32, y + 40);
                g.drawLine(x + 32, y + 40, x + 26, y + 52);
            }
            if (getEtapa() == 2) {
                g.drawLine(x + 48, y + 26, x + 40, y + 46);
                g.drawLine(x + 40, y + 46, x + 50, y + 62);
            }
            g.setStroke(new BasicStroke(1));
        }
    }
}