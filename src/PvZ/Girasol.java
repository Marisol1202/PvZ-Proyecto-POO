package PvZ;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

// El girasol lo uso para juntar soles y poder comprar las otras plantas, no ataca.
// Voy contando el tiempo hasta que le toca crear un Sol. Todavia hay que darle clic para recogerlo.
// El primero sale rapido y los demas tienen tiempos un poco distintos para que no salgan juntos.
public class Girasol extends Planta {

    public static final int COSTO = 50;
    public static final int RECARGA = 450; // 7 segundos y medio para volver a comprarlo
    private static final int TIEMPO_SOL = 1680; // 28 segundos entre soles como tiempo base
    private static final int MS_POR_TICK = 16;
    private static final int BRILLO_ANTES = 60; // Empieza a brillar un segundo antes de sacar el sol
    private static final int BRILLO_DESPUES = 20; // Tiempo que tarda en quitarse el brillo
    private static final float BRILLO_MAX = 0.55f; // Cantidad de amarillo que le pongo
    private static final Animacion ANIMACION = new Animacion("Modern/SunIdle", 33, 1.0);
    private static final Random RANDOM = new Random();

    // El primer sol sale a los 10 segundos.
    private int contador = 0;
    private int intervalo=600;
    private static final Animacion PRODUCIR=new Animacion("Modern/SunProduce",33,1.0);
    private int tiempo = RANDOM.nextInt(3000); // Tiempo al azar para que no se muevan todos igual
    private int apagando = 0; // Cuantas vueltas faltan para que se quite el brillo

    // Llamo este metodo al inicio para que ya esten cargadas las imagenes.
    public static void precargar() { }

    public Girasol(int fila, int columna) {
        super(fila, columna, 300, COSTO);
    }

    @Override
    public void actualizar(Juego juego) {
        tiempo += juego.msPaso();
        contador++;
        if (apagando > 0) apagando--;

        if (contador >= intervalo) {
            // Creo el sol al lado del girasol para poder recogerlo con el mouse.
            juego.agregarSol(Sol.deGirasol(getX() + Juego.CELDA_ANCHO / 2.0, getY() + 30, juego.getRandom()));
            contador = 0; intervalo=TIEMPO_SOL-90+RANDOM.nextInt(181);
            apagando = BRILLO_DESPUES;
        }
    }

    // Voy aumentando el amarillo antes de que salga el sol y luego lo bajo.
    private float brillo() {
        int falta = intervalo - contador;
        if (falta <= BRILLO_ANTES) {
            return BRILLO_MAX * (1f - falta / (float) BRILLO_ANTES);
        }
        return BRILLO_MAX * apagando / BRILLO_DESPUES;
    }

    @Override
    public void dibujar(Graphics2D g) {
        if (ANIMACION.estaCargada()) {
            int falta=intervalo-contador;
            if(PRODUCIR.estaCargada()&&(falta<=60||apagando>0)){int t=falta<=60?(60-falta)*16:960+(20-apagando)*16;dibujarAnimacion(g,PRODUCIR,Math.min(t,PRODUCIR.getDuracion()-1),brillo());}
            else dibujarAnimacion(g, ANIMACION, tiempo, brillo());
        } else {
            // Si no carga la animacion dibujo el girasol con figuras.
            int x = (int) getX(), y = (int) getY();
            g.setColor(Color.YELLOW);
            g.fillOval(x + 8, y + 12, 56, 56);
            g.setColor(new Color(120, 70, 20));
            g.fillOval(x + 23, y + 27, 26, 26);
        }
    }
}