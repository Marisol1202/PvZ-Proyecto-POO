package PvZ;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.BasicStroke;

// Aqui manejo la pala que sirve para quitar una planta cuando ya no la quiero en esa casilla.
// Antes de quitarla reviso que la casilla exista y que no este vacia.
public class Pala {
    private boolean seleccionada;
    private static final java.awt.Image SPRITE = Recursos.cargar("UI/pala.png");

    public boolean estaSeleccionada() {
        return seleccionada;
    }

    public void seleccionar() {
        seleccionada = true;
    }

    public void cancelar() {
        seleccionada = false;
    }

    public boolean quitarPlanta(Planta[][] tablero, int fila, int columna) {
        if (!seleccionada || fila < 0 || fila >= tablero.length ||
                columna < 0 || columna >= tablero[fila].length ||
                tablero[fila][columna] == null) {
            return false;
        }
        tablero[fila][columna] = null;
        cancelar();
        return true;
    }

    public void dibujar(Graphics2D original, int x, int y, double escala) {
        Graphics2D g = (Graphics2D) original.create();
        g.translate(x, y);
        g.scale(escala, escala);
        if (SPRITE != null) { g.drawImage(SPRITE,0,0,52,(int)(52.0*SPRITE.getHeight(null)/SPRITE.getWidth(null)),null); g.dispose(); return; }
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(110, 65, 35));
        g.drawLine(9, 9, 30, 30);
        g.setColor(new Color(150, 35, 30));
        g.drawRoundRect(1, 1, 12, 12, 5, 5);
        g.setColor(new Color(185, 190, 195));
        g.fillPolygon(new int[]{24, 36, 48, 45, 36}, new int[]{30, 24, 36, 45, 48}, 5);
        g.setColor(new Color(70, 75, 80));
        g.drawPolygon(new int[]{24, 36, 48, 45, 36}, new int[]{30, 24, 36, 45, 48}, 5);
        g.dispose();
    }
}
