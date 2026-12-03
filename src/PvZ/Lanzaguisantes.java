package PvZ;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

// En esta clase manejo el lanzaguisantes. Antes de disparar reviso si hay un zombie en su fila.
// El guisante tiene que salir cuando abre la boca, no desde que empieza la animacion.
// En Proyectil manejo lo que pasa con el guisante despues de que sale de la planta.
public class Lanzaguisantes extends Planta {

    public static final int COSTO = 100;
    public static final int RECARGA = 450; // 7 segundos y medio para volver a comprarla
    private static final int MS_POR_TICK = 16; // 16 milisegundos, un segundo tiene 1000 milisegundos
    private static final int CADENCIA = 1425; // Tiempo entre disparos, casi un segundo y medio
    private static final double MOMENTO_GUISANTE = 0.6; // El guisante sale al llegar al 60 por ciento del disparo
    private static final int ALTO_SPRITE = 60; // Altura de la imagen

    // Cargo las dos animaciones una vez para que las usen todos los lanzaguisantes.
    private static final Animacion QUIETO = new Animacion("Modern/PeaIdle", 33, 1.0);
    private static final Animacion DISPARO = new Animacion("Modern/PeaShoot", 33, 1.0);
    private static final Random RANDOM = new Random();

    private int tiempoQuieto = RANDOM.nextInt(2000); // Empiezo en un tiempo al azar para que no se muevan todos igual
    private int tiempoDisparo = -1; // Uso -1 para saber que no esta disparando

    // Este metodo lo llamo al iniciar el juego para que se carguen las imagenes de arriba antes de plantar.
    public static void precargar() { }

    // Con super le mando a Planta su fila, columna, 300 de vida y lo que cuesta.
    public Lanzaguisantes(int fila, int columna) {
        super(fila, columna, 300, COSTO);
    }

    @Override
    // Aqui voy contando el tiempo para saber cuando tiene que salir el siguiente guisante.
    public void actualizar(Juego juego) {
        tiempoQuieto += juego.msPaso();
        boolean hayZombie = juego.primerZombieDelante(getFila(), getX()) != null;
        int momento = (int) (CADENCIA * MOMENTO_GUISANTE);

        if (tiempoDisparo >= 0) { // está disparando
            int antes = tiempoDisparo;
            tiempoDisparo += juego.msPaso();

            if (antes < momento && tiempoDisparo >= momento) {
                juego.agregarProyectil(new Proyectil(getFila(), getX() + 53, getY() + 25));
            }
            if (tiempoDisparo >= CADENCIA) {
                if (hayZombie) {
                    tiempoDisparo -= CADENCIA; // sigue disparando sin pausa
                } else {
                    tiempoDisparo = -1; // ya no hay zombies: vuelve a quieto
                }
            }
        } else if (hayZombie) {
            tiempoDisparo = 0; // empieza a disparar
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        if (tiempoDisparo >= 0 && DISPARO.estaCargada()) {
            // La animación se estira para durar lo mismo que la cadencia (1.5 s)
            int t = (int) ((long) tiempoDisparo * DISPARO.getDuracion() / CADENCIA);
            dibujarAnimacion(g, DISPARO, t);
        } else if (QUIETO.estaCargada()) {
            dibujarAnimacion(g, QUIETO, tiempoQuieto);
        } else {
            // Si no se encuentran los archivos de imagen, uso figuras
            int x = (int) getX(), y = (int) getY();
            g.setColor(new Color(40, 160, 40));
            g.fillOval(x + 12, y + 20, 45, 45);
            g.fillRect(x + 47, y + 35, 20, 12);
            g.setColor(Color.BLACK);
            g.fillOval(x + 37, y + 30, 8, 8);
        }
    }
}