package PvZ;
import java.awt.Graphics2D;
// Este es el zombie que sale primero cuando viene una gran horda, tiene 200 de vida.
// El 3 es para que se dibuje con su bandera, en Oleada decido cuando sale.
public class ZombieBandera extends Zombie {
    public ZombieBandera(int fila) { super(fila,200,VELOCIDAD_NORMAL*1.15,100); }
    @Override public void dibujar(Graphics2D g) { dibujarZombie(g,3); }
}
