package PvZ;

import java.awt.Color;
import java.awt.Graphics2D;

// Este es el zombie de cono, tiene 500 de vida, 200 del cuerpo y 300 del cono.
// Le mando un 1 a dibujarZombie para que se vea con el cono.
public class ZombieCono extends Zombie {

    public ZombieCono(int fila) {
        super(fila, 500, VELOCIDAD_NORMAL, 100);
    }

    @Override
    public void dibujar(Graphics2D g) {
        dibujarZombie(g, 1);
    }
}
