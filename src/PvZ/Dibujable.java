package PvZ;

import java.awt.Graphics2D;

// Esta interfaz la uso para todo lo que necesito mostrar en pantalla.
// Graphics2D es lo que uso para dibujar las imagenes y las figuras.
// No pongo aqui como se dibuja cada cosa porque eso depende de la clase.
public interface Dibujable {
    void dibujar(Graphics2D g);
}
