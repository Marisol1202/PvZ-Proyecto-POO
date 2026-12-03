package PvZ;

import java.util.Random;

public class Oleada {
    public static final int TOTAL = 3;
    // Como el juego se actualiza 60 veces por segundo, multiplico los segundos por 60.
    public static final int PRIMER_ZOMBIE = 50 * 60, SEGUNDA = 155 * 60, FINAL = 260 * 60;

    // Puse los zombies en este arreglo usando letras para no tener que crear cada ronda a mano.
    // En la primera ronda no meto cubetas porque todavia estamos juntando soles y plantando.
    // N es normal, C es cono, B es cubeta y F es el de la bandera.
    private static final String[] TIPOS = {
        "",
        "NNNNNNCNCNC", // Primera ronda: 8 normales y 3 conos
        "FNNCNCNBNCCNNBC", // Segunda ronda: 7 normales, 5 conos, 2 cubetas y 1 bandera
        "FNCNCBNCBCNCBCNBNBC" // Ultima ronda: 6 normales, 7 conos, 5 cubetas y 1 bandera
    };
    private final int numero;
    private int generados, espera, filaAnterior = -1;
    private final int[] filasIniciales = {0, 1, 2, 3, 4};

    public Oleada(int numero) {
        if (numero < 1 || numero > TOTAL) throw new IllegalArgumentException("Oleada invalida");
        this.numero = numero;
        espera = numero == 1 ? PRIMER_ZOMBIE : aviso(numero);
    }

    // La primera ronda no lleva el aviso de gran horda, las otras dos si.
    public static int aviso(int numero) { return numero == 3 ? 600 : 420; }
    public int getNumero() { return numero; }
    public int getCantidad() { return TIPOS[numero].length(); }
    public int getGenerados() { return generados; }
    public int faltaParaPrimero() { return generados == 0 ? espera : Integer.MAX_VALUE; }
    public boolean agotada() { return generados == getCantidad(); }

    public Zombie actualizar(Random random) {
        // Si todavia no es hora de sacar otro zombie regreso null.
        if (agotada() || --espera > 0) return null;
        int indice = generados++, fila;
        if (numero == 1 && indice < 5) {
            // Para que no salgan todos en una misma fila, los primeros cinco los reparto en las cinco filas al azar.
            int j = indice + random.nextInt(5 - indice);
            int v = filasIniciales[j]; filasIniciales[j] = filasIniciales[indice];
            filasIniciales[indice] = v; fila = v;
        } else {
            do { fila = random.nextInt(Juego.FILAS); } while (fila == filaAnterior);
        }
        filaAnterior = fila;

        // Voy sacando los zombies poco a poco para que no aparezcan todos de golpe.
        // En la ultima ronda dejo menos tiempo entre uno y otro.
        if (numero == 1) espera = 9 * 60;
        else if (numero == 2) espera = (indice < 2 ? 3 : 7) * 60;
        else espera = (indice < 3 ? 2 : 4) * 60;

        // Regreso un Zombie, sea normal, cono, cubeta o bandera.
        // Como todos heredan de Zombie puedo guardarlos juntos en la lista del juego.
        switch (TIPOS[numero].charAt(indice)) {
            case 'F': return new ZombieBandera(fila);
            case 'C': return new ZombieCono(fila);
            case 'B': return new ZombieBalde(fila);
            default: return new ZombieNormal(fila);
        }
    }
}
