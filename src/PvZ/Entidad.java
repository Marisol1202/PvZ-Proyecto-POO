package PvZ;

import java.awt.Graphics2D;

// Esta clase la uso como base de las plantas, zombies y guisantes.
// Como todos tienen una posicion y vida, mejor dejo eso aqui en vez de repetirlo en cada clase.
// La clase es abstracta porque no voy a poner una Entidad como tal en el jardin.
// Los atributos son privados, para saber su valor uso los get y para quitar vida uso recibirDanio.
public abstract class Entidad implements Actualizable, Dibujable {

    // x e y son la posicion. Las dejo privadas para no cambiarlas directamente desde otras clases.
    private double x;
    private double y;
    private int vida;

    // En el constructor recibo la posicion y la vida con la que va a empezar el objeto.
    public Entidad(double x, double y, int vida) {
        this.x = x;
        this.y = y;
        this.vida = vida;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    // Con este get puedo consultar cuanta vida tiene sin tocar el atributo privado.
    public int getVida() { return vida; }

    // Si todavia tiene mas de 0 de vida lo considero vivo.
    public boolean estaVivo() {
        return vida > 0;
    }

    // Le resto el daño a la vida, pero con Math.max evito que quede en numeros negativos.
    public void recibirDanio(int danio) {
        vida = Math.max(0, vida - danio);
    }

    // Estos metodos los pueden usar las clases hijas para mover al personaje.
    protected void moverX(double dx) {
        x += dx;
    }

    protected void moverY(double dy) { y += dy; }

    public abstract void actualizar(Juego juego);
    public abstract void dibujar(Graphics2D g);
}