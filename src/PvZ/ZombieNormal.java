package PvZ;

import java.awt.Color;
import java.awt.Graphics2D;

// Este es el zombie normal, con super le mando a Zombie su fila, vida, velocidad y daño.
// Como hereda de Zombie no tengo que volver a poner como camina o come las plantas.
public class ZombieNormal extends Zombie {

    public ZombieNormal(int fila) {
        super(fila, 200, VELOCIDAD_NORMAL, 100);
    }

    @Override
    public void dibujar(Graphics2D g) {
        dibujarZombie(g, 0);
    }
}
