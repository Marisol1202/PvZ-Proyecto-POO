package PvZ;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;

// Cada guisante que dispara la planta lo manejo como un objeto aparte que va hacia la derecha.
// Cuando toca un zombie le quita 20 de vida, suena el golpe y se elimina el guisante.
public class Proyectil extends Entidad {

    private static final double VELOCIDAD = Juego.CELDA_ANCHO*4.5/60;
    private static final int DANIO = 20;
    private static final int TAMANO = 24;
    private static final Image SPRITE = Recursos.cargar("plantas/Guisante.png");

    private final int fila;
    
        // Llamo este metodo al inicio para que Java cargue la imagen del guisante antes de usarla.
    public static void precargar() { }
    
    public Proyectil(int fila, double x, double y) {
        super(x, y, 1);
        this.fila = fila;
    }

    @Override
    // Muevo el guisante y reviso si ya le pego a un zombie. El sonido depende de si trae proteccion.
    public void actualizar(Juego juego) {
        moverX(VELOCIDAD);

        Zombie objetivo = juego.zombieQueToca(fila, getX() + TAMANO / 2);
        if (objetivo != null) {
            int vidaAntes = objetivo.getVida();
            objetivo.recibirDanio(DANIO);
            if (vidaAntes > 200 && objetivo instanceof ZombieBalde) juego.sonidoAleatorio("metal1", "metal2");
            else if (vidaAntes > 200 && objetivo instanceof ZombieCono) juego.sonidoAleatorio("plastico1", "plastico2");
            else juego.sonidoAleatorio("impacto1", "impacto2", "impacto3");
            recibirDanio(1); // Ya golpeo al zombie, quito el guisante
        } else if (getX() > Juego.ANCHO) {
            recibirDanio(1); // Si se sale de la pantalla tambien lo quito
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        int x = (int) getX(), y = (int) getY();
        if (SPRITE != null) {
            g.drawImage(SPRITE, x, y, TAMANO, TAMANO, null);
        } else {
            g.setColor(new Color(100, 220, 60));
            g.fillOval(x, y, TAMANO, TAMANO);
        }
    }
}