package PvZ;

// Esta interfaz la uso para las cosas que cambian mientras jugamos.
// Por ejemplo el zombie tiene que caminar y el girasol tiene que sacar soles.
// Cada clase pone lo que tiene que hacer dentro de actualizar.
public interface Actualizable {
    void actualizar(Juego juego);
}