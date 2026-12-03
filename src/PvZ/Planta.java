package PvZ;

import java.awt.Graphics2D;
import java.awt.Image;

// Aqui pongo lo que tienen en comun las plantas para no repetirlo en cada clase.
// Con la fila y la columna saco la posicion que le toca en el jardin.
// No todas hacen lo mismo, el girasol da soles y la nuez solo aguanta golpes.
// Por eso cada planta tiene su actualizar y dibujar por separado.
public abstract class Planta extends Entidad {

    private final int fila;
    private final int columna;
    private final int costo;

    private static final int DURACION_DESTELLO = 12; // Cuanto dura el brillo blanco cuando le hacen daño
    private int destello = 0;

    public Planta(int fila, int columna, int vida, int costo) {
        super(Juego.IZQ + columna * Juego.CELDA_ANCHO, Juego.ARRIBA + fila * Juego.CELDA_ALTO, vida);
        this.fila = fila;
        this.columna = columna;
        this.costo = costo;
    }

    public int getFila() { return fila; }
    public int getColumna() { return columna; }
    public int getCosto() { return costo; }

    // Dibuja la imagen centrada en su casilla, con la base apoyada abajo
    protected void dibujarCentrado(Graphics2D g, Image img, int alto) {
        int ancho = img.getWidth(null) * alto / img.getHeight(null); // respeta la proporción
        int x = (int) getX() + (Juego.CELDA_ANCHO - ancho) / 2;
        int y = (int) getY() + Juego.CELDA_ALTO - alto - 4;
        g.drawImage(img, x, y, ancho, alto, null);
    }

    // Aparte de quitarle vida hago que se vea blanca un momento cuando la muerden.
    @Override
    public void recibirDanio(int danio) {
        super.recibirDanio(danio);
        destello = DURACION_DESTELLO;
    }

    protected void dibujarAnimacion(Graphics2D g, Animacion animacion, int milisegundos) {
        dibujarAnimacion(g, animacion, milisegundos, 0);
    }

    // Aqui tambien puedo ponerle brillo amarillo, 0 es sin brillo y 1 es todo amarillo.
    protected void dibujarAnimacion(Graphics2D g, Animacion animacion, int milisegundos, float amarillo) {
        int centroX = (int) getX() + Juego.CELDA_ANCHO / 2;
        int baseY = (int) getY() + Juego.CELDA_ALTO - 4;
        float brillo = 0.6f * destello / DURACION_DESTELLO; // Voy bajando el brillo poco a poco
        if (destello > 0) destello--;
        Graphics2D copia=(Graphics2D)g.create();
        // Ajusto el tamaño de la imagen para que no se vea aplastada al dibujarla.
        copia.translate(centroX,baseY);copia.scale(1.24/1.62*.5,.5);
        animacion.dibujar(copia,milisegundos,0,0,brillo,amarillo);copia.dispose();
    }
}