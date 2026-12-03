package PvZ;

import java.awt.Color;
import java.awt.Graphics2D;

// La papa explosiva primero se entierra, espera un rato y despues sale lista para explotar.
// Cuando la pisa un zombie empieza la explosion y mata a todos los que tenga cerca.
// Manejo por separado cada parte para que no se reproduzcan todas las animaciones juntas.
public class Mina extends Planta {

    public static final int COSTO = 25;
    public static final int RECARGA = 1800; // 30 segundos para volver a comprar la papa
    private static final int TIEMPO_ARMADO = 900; // 15 segundos antes de que empiece a salir de la tierra
    private static final double RADIO_CASILLAS = 1.15; // Distancia que alcanza la explosion medida en casillas
    private static final int MS_POR_TICK = 16;
    private static final double ESCALA = 0.52; // Escala de 0.52 (52 por ciento)

    // Aqui cargo las imagenes de cada cosa que hace la papa.
    private static final Animacion PLANTAR   = new Animacion("Modern/MinePlant", 33, 1.0);
    private static final Animacion ENTERRADA = new Animacion("Modern/MineBuried", 33, 1.0);
    private static final Animacion SALIR     = new Animacion("Modern/MineGrow", 33, 1.0);
    private static final Animacion LISTA     = new Animacion("Modern/MineIdle", 33, 1.0);
    private static final Animacion PREPARAR  = new Animacion("Modern/MineExplode", 33, 1.0);
    private static final Animacion EXPLOTAR  = new Animacion("Modern/MineBlast", 33, 1.0);

    // Estos son los pasos por los que tiene que pasar desde que la planto.
    private enum Estado { PLANTANDO, ENTERRADA, SALIENDO, ARMADA, PREPARANDO, EXPLOTANDO }

    private Estado estado = Estado.PLANTANDO;
    private int tiempo = 0; // Tiempo en milisegundos que lleva en el estado actual
    private int contadorArmado = 0; // Cuantas actualizaciones lleva desde que la plante

    // Llamo este metodo al iniciar para precargar las imagenes de la papa.
    public static void precargar() { }

    public Mina(int fila, int columna) {
        super(fila, columna, 300, COSTO);
    }

    public boolean estaArmada() {
        return estado == Estado.ARMADA;
    }

    // Este metodo privado lo uso para pasar de un estado a otro y volver a contar el tiempo desde cero.
    private void cambiarA(Estado nuevo) {
        estado = nuevo;
        tiempo = 0; // Regreso el tiempo a cero para empezar la nueva animacion
    }

    @Override
    // Uso switch porque la papa hace algo diferente dependiendo de en que estado se encuentre.
    public void actualizar(Juego juego) {
        tiempo += juego.msPaso();

        switch (estado) {
            case PLANTANDO: // Animacion al plantar
                contadorArmado++;
                if (tiempo >= PLANTAR.getDuracion()) cambiarA(Estado.ENTERRADA);
                break;

            case ENTERRADA: // Espera bajo tierra
                contadorArmado++;
                if (contadorArmado >= TIEMPO_ARMADO) cambiarA(Estado.SALIENDO);
                break;

            case SALIENDO: // Sale de la tierra
                if (tiempo >= SALIR.getDuracion()) cambiarA(Estado.ARMADA);
                break;

            case ARMADA: // Ya esta lista y espera un zombie
                if (juego.zombiePisaMina(getFila(), getColumna())) {
                    cambiarA(Estado.PREPARANDO);
                }
                break;

            case PREPARANDO: // Empieza la animacion antes de explotar
                if (tiempo >= PREPARAR.getDuracion()) {
                    // Antes solo mataba al primero. Ahora recorro todos los zombies que estan cerca de la papa.
                    // Los busco hasta el momento en que explota porque se pueden seguir moviendo.
                    // Si estan dentro del radio no importa si traen cono o cubeta.
                    for (Zombie z : juego.zombiesEnRadio(getFila(), getColumna(), RADIO_CASILLAS)) {
                        z.recibirDanio(z.getVida()); // Le quito toda la vida que le queda
                    }
                    juego.sonido("explosion"); cambiarA(Estado.EXPLOTANDO);
                }
                break;

            case EXPLOTANDO: // Animacion de explosion
                if (tiempo >= EXPLOTAR.getDuracion()) {
                    super.recibirDanio(getVida()); // Cuando termina la animacion quito la papa
                }
                break;
        }
    }

    // Si ya esta por explotar o explotando no dejo que se la coman.
    @Override
    public void recibirDanio(int danio) {
        if (estado == Estado.PREPARANDO || estado == Estado.EXPLOTANDO) return;
        super.recibirDanio(danio);
    }

    @Override
    public void dibujar(Graphics2D g) {
        Animacion animacion;
        boolean enBucle = false;

        switch (estado) {
            case PLANTANDO:  animacion = PLANTAR; break;
            case ENTERRADA:  animacion = ENTERRADA; enBucle = true; break;
            case SALIENDO:   animacion = SALIR; break;
            case ARMADA:     animacion = LISTA; enBucle = true; break;
            case PREPARANDO: animacion = PREPARAR; break;
            default:         animacion = EXPLOTAR;
        }

        if (animacion.estaCargada()) {
            // Las que no van en bucle se quedan en su último cuadro al terminar
            int t = enBucle ? tiempo : Math.min(tiempo, animacion.getDuracion() - 1);
            dibujarAnimacion(g, animacion, t);
        } else {
            // Si no se encuentran las imágenes: figuras simples
            int x = (int) getX(), y = (int) getY();
            g.setColor(new Color(150, 110, 60));
            if (estado == Estado.PLANTANDO || estado == Estado.ENTERRADA) {
                g.fillOval(x + 22, y + 62, 30, 16);
            } else {
                g.fillOval(x + 14, y + 40, 44, 36);
            }
            g.setColor(Color.RED);
            g.fillOval(x + 30, y + 40, 12, 12);
        }
    }
}