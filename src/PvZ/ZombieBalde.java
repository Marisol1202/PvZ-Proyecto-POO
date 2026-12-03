package PvZ;

import java.awt.Color;
import java.awt.Graphics2D;

// Este es el de la cubeta, tiene 1000 de vida contando el cuerpo y la cubeta.
// No vuelvo a poner como camina o ataca porque eso ya lo tengo en Zombie.
public class ZombieBalde extends Zombie {

    public ZombieBalde(int fila) {
        super(fila, 1000, VELOCIDAD_NORMAL, 100);
    }

    @Override
    public void dibujar(Graphics2D g) {
        dibujarZombie(g, 2);
    }
}
