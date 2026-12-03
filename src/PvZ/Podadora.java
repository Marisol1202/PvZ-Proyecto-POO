package PvZ;

import java.awt.*;
import java.util.List;

// Tengo una podadora en cada fila que solo se puede usar una vez.
// Cuando la toca un zombie la mando hacia la derecha y mata a los que encuentre en esa fila.
// Utilizada significa que ya la gaste y activa que todavia se esta moviendo.
public class Podadora implements Dibujable, Actualizable {
    private static final Image SPRITE = Recursos.cargar("UI/podadora.png");
    private final int fila;
    private double x = Juego.IZQ - 59;
    private boolean utilizada, activa;
    public Podadora(int fila) { this.fila = fila; }
    public int getFila() { return fila; }
    public boolean estaUtilizada() { return utilizada; }
    public boolean estaActiva() { return activa; }
    // Reviso que el zombie este vivo, en la misma fila y tocando el espacio de la podadora.
    public boolean toca(Zombie z) {
        return z.getFila()==fila && z.estaVivo() && z.bordeIzquierdo()<=x+46 && z.bordeDerecho()>=x+5;
    }
    // Si ya la use regreso false, si no la marco como utilizada y empiezo a moverla.
    public boolean activar() {
        if (utilizada) return false;
        utilizada = true;
        activa = true;
        return true;
    }
    // Recorro los zombies y les quito toda la vida a los que toca la podadora.
    public void barrer(List<Zombie> zombies) {
        if (!activa) return;
        for (Zombie z : zombies) {
            if (z.estaVivo() && z.getFila() == fila && z.bordeIzquierdo() <= x + 54 && z.bordeDerecho() >= x - 9) {
                z.recibirDanio(z.getVida());
            }
        }
    }
    @Override public void actualizar(Juego juego) {
        if (!activa) return;
        x += 9;
        barrer(juego.getZombies());
        if (x > Juego.ANCHO) activa = false;
    }
    @Override public void dibujar(Graphics2D original) {
        if (utilizada && !activa) return;
        Graphics2D g = (Graphics2D) original.create();
        g.translate((int)x, Juego.ARRIBA + fila * Juego.CELDA_ALTO + 43);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (SPRITE != null) { g.drawImage(SPRITE,0,-14,58,56,null); g.dispose(); return; }
        g.setColor(new Color(0,0,0,80)); g.fillOval(0,29,57,12);
        g.setStroke(new BasicStroke(4)); g.setColor(new Color(55,58,53));
        g.drawLine(18,19,2,-5); g.drawLine(2,-5,13,-5);
        g.setColor(new Color(157,32,24)); g.fillRoundRect(7,15,48,22,9,9);
        g.setColor(new Color(225,68,44)); g.fillRoundRect(10,14,42,13,7,7);
        g.setColor(new Color(54,58,62)); g.fillRoundRect(22,5,24,19,6,6);
        g.setColor(new Color(27,29,30)); g.fillOval(8,27,15,15); g.fillOval(40,27,15,15);
        g.setColor(Color.LIGHT_GRAY); g.fillOval(12,31,7,7); g.fillOval(44,31,7,7);
        g.dispose();
    }
}
