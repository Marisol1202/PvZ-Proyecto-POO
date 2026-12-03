package PvZ;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Random;

// Aqui manejo los soles que caen del cielo o salen de los girasoles.
// No lo hice hijo de Entidad porque al sol no le tengo que quitar vida.
// Pero si uso las interfaces para poder actualizarlo y dibujarlo.
// Cada sol vale 25 y se suma al contador cuando lo recogemos.
// Puede estar cayendo, brincando, esperando en el piso o yendo al contador.
public class Sol implements Dibujable, Actualizable {

    public static final int VALOR = 25; // Cuantos soles suma al recogerlo
    public static final int TAMANO = 80; // Tamaño de la imagen
    private static final int TIEMPO_EN_SUELO = 450; // 7 segundos y medio esperando en el piso
    private static final int TIEMPO_PARPADEO = 60; // Un segundo parpadeando antes de desaparecer
    private static final double GRAVEDAD = 0.15; // Para que el sol que sale del girasol vuelva a caer
    private static final Image SPRITE = cargarSprite();

    private enum Estado { CAYENDO, BRINCANDO, EN_SUELO, RECOGIDO }

    private Estado estado;
    private double x, y; // Posicion de la esquina de arriba a la izquierda
    private double velX, velY;
    private final double destinoY; // Posicion donde se va a detener
    private int contador = 0; // Cuantas vueltas lleva esperando en el piso
    private double angulo = 0; // Angulo para que vaya girando despacio
    private boolean terminado = false;

    private Sol(Estado estado, double x, double y, double velX, double velY, double destinoY) {
        this.estado = estado;
        this.x = x;
        this.y = y;
        this.velX = velX;
        this.velY = velY;
        this.destinoY = destinoY;
    }

    // Aqui creo un sol que cae del cielo en una parte al azar del jardin.
    // Tarda entre 3 y 6 segundos en caer, depende de que tan abajo vaya a caer.
    public static Sol delCielo(Random random) {
        double anchoJardin = Juego.COLUMNAS * Juego.CELDA_ANCHO - TAMANO;
        double altoJardin = Juego.FILAS * Juego.CELDA_ALTO - TAMANO;

        double x = Juego.IZQ + random.nextDouble() * anchoJardin;
        double fraccion = random.nextDouble(); // 0 es arriba y 1 es abajo
        double destino = Juego.ARRIBA + fraccion * altoJardin;
        double inicio = -TAMANO; // Empieza fuera de la pantalla
        double segundos = 3 + 3 * fraccion;
        double velocidad = (destino - inicio) / (segundos * 60); // Cuanto se mueve en cada vuelta del juego

        return new Sol(Estado.CAYENDO, x, inicio, 0, velocidad, destino);
    }

    // El sol del girasol brinca un poco y cae junto a la planta.
    public static Sol deGirasol(double centroX, double centroY, Random random) {
        double x = centroX - TAMANO / 2.0;
        double y = centroY - TAMANO / 2.0;
        double velX = random.nextDouble() * 2 - 1; // Lo mando un poco a la izquierda o derecha al azar
        return new Sol(Estado.BRINCANDO, x, y, velX, -3.5, y + 20);
    }

    private static Image cargarSprite() {
        Image img = Recursos.cargar("herramientas/Sol.png");
        if (img == null) return null;
        // Cambio el tamaño una sola vez.
        BufferedImage chica = new BufferedImage(TAMANO, TAMANO, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = chica.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img, 0, 0, TAMANO, TAMANO, null);
        g.dispose();
        return chica;
    }

    public static Image getSprite() { return SPRITE; }

    // Llamo este metodo al inicio para tener la imagen cargada.
    public static void precargar() { }

    public boolean estaTerminado() { return terminado; }

    // Reviso si el clic que hice esta dentro de la imagen del sol.
    public boolean contiene(int mx, int my) {
        double cx = x + TAMANO / 2.0, cy = y + TAMANO / 2.0;
        double dx = mx - cx, dy = my - cy;
        return estado != Estado.RECOGIDO && dx * dx + dy * dy <= (TAMANO / 2.0) * (TAMANO / 2.0);
    }

    // Cuando lo recojo lo mando hacia el contador de arriba.
    public void recoger() {
        estado = Estado.RECOGIDO;
    }

    @Override
    public void actualizar(Juego juego) {
        angulo += 0.01;

        switch (estado) {
            case CAYENDO:
                y += velY;
                if (y >= destinoY) {
                    y = destinoY;
                    estado = Estado.EN_SUELO;
                }
                break;

            case BRINCANDO:
                x += velX;
                y += velY;
                velY += GRAVEDAD;
                if (velY > 0 && y >= destinoY) {
                    y = destinoY;
                    estado = Estado.EN_SUELO;
                }
                break;

            case EN_SUELO:
                contador++;
                if (contador >= TIEMPO_EN_SUELO + TIEMPO_PARPADEO) {
                    terminado = true; // No lo recogimos a tiempo y desaparece
                }
                break;

            case RECOGIDO:
                // Lo voy acercando al contador de soles.
                x += (Juego.SOL_META_X - x) * 0.15;
                y += (Juego.SOL_META_Y - y) * 0.15;
                if (Math.abs(x - Juego.SOL_META_X) < 4 && Math.abs(y - Juego.SOL_META_Y) < 4) {
                    terminado = true;
                }
                break;
        }
    }

    @Override
    public void dibujar(Graphics2D g0) {
        if (SPRITE == null) return;

        float transparencia = 1f;
        if (estado == Estado.EN_SUELO && contador > TIEMPO_EN_SUELO) {
            if ((contador / 6) % 2 == 1) return; // Lo muestro y lo oculto para que parpadee
            transparencia = 1f - (contador - TIEMPO_EN_SUELO) / (float) TIEMPO_PARPADEO * 0.7f;
        }

        Graphics2D g = (Graphics2D) g0.create(); // Hago una copia para no cambiar como se dibuja lo demas
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, transparencia));
        g.rotate(angulo, x + TAMANO / 2.0, y + TAMANO / 2.0);
        g.drawImage(SPRITE, (int) x, (int) y, null);
        g.dispose();
    }
}