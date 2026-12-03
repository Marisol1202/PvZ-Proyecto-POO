package PvZ;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import org.w3c.dom.Node;

// Aqui manejo las imagenes que se van mostrando una despues de otra para formar una animacion.
// Tomo el tamaño del personaje de la primera imagen sin contar las partes transparentes.
// Esto sirve para que el personaje no cambie de tamaño cuando pasa de caminar a atacar.
// Guardo las imagenes desde que las cargo para no estar abriendo archivos mientras jugamos.
// Con el tiempo que ha pasado saco cual imagen toca mostrar.
// Tambien guardo las imagenes blancas para los golpes y amarillas para cuando sale un sol.
public class Animacion {

    private final List<BufferedImage> lista = new ArrayList<>();
    private final List<Integer> tiempos = new ArrayList<>();
    private final int alto; // Altura que quiero que tenga el personaje

    private BufferedImage[] cuadros;
    private int[] inicio; // Tiempo en el que empieza cada imagen
    private int duracion; // Cuanto dura toda la animacion en milisegundos

    private BufferedImage[] blancos; // Imagenes blancas para cuando reciben daño
    private BufferedImage[] amarillos; // Imagenes amarillas para el brillo del girasol

    private double escala = -1; // La escala se calcula con la primera imagen
    private int anclaX, anclaY; // Punto donde van los pies para que no se mueva de lugar

    // Este constructor lo uso cuando la animacion viene en un GIF.
    public Animacion(String nombre, int alto) {
        this.alto = alto;
        try {
            URL ruta = Animacion.class.getResource("/Sprites/" + nombre);
            if (ruta == null) {
                System.out.println("No se encontró: Sprites/" + nombre);
            } else {
                leerGif(ruta);
            }
        } catch (Exception e) {
            System.out.println("Error al leer " + nombre + ": " + e.getMessage());
        }
        terminar();
    }

    // Este otro lo uso cuando tengo una carpeta con imagenes numeradas.
    // Por ejemplo 20 milisegundos por imagen y 72 pixeles de altura.
    // Si hay un tiempos.txt uso los tiempos que vienen ahi.
    public Animacion(String carpeta, int msPorCuadro, int alto) {
        this.alto = alto;
        cargarCarpeta(carpeta, msPorCuadro);
        terminar();
    }

    // Si hay un ancla.txt saco de ahi el punto donde van los pies.
    // Uso la misma escala para todas las animaciones del personaje.
    // Por ejemplo 0.58 es el 58 por ciento de su tamaño.
    public Animacion(String carpeta, int msPorCuadro, double escala) {
        this.alto = 0;
        this.escala = escala;
        int[] ancla = leerNumeros(carpeta, "ancla.txt");
        if (ancla != null && ancla.length >= 2) {
            anclaX = (int) Math.round(ancla[0] * escala);
            anclaY = (int) Math.round(ancla[1] * escala);
        }
        cargarCarpeta(carpeta, msPorCuadro);
        if (ancla == null && !lista.isEmpty()) { // Si no hay punto de apoyo uso el centro de abajo
            anclaX = lista.get(0).getWidth() / 2;
            anclaY = lista.get(0).getHeight();
        }
        terminar();
    }

    private void cargarCarpeta(String carpeta, int msPorCuadro) {
        try {
            int[] tiemposArchivo = leerNumeros(carpeta, "tiempos.txt");
            for (int i = 0; ; i++) {
                URL ruta = Animacion.class.getResource("/Sprites/" + carpeta + "/" + i + ".png");
                if (ruta == null) break; // Si ya no hay otra imagen termino de leer
                int ms = (tiemposArchivo != null && i < tiemposArchivo.length) ? tiemposArchivo[i] : msPorCuadro;
                agregarCuadro(ImageIO.read(ruta), ms);
            }
            if (lista.isEmpty()) {
                System.out.println("No se encontró: Sprites/" + carpeta + "/0.png");
            }
        } catch (Exception e) {
            System.out.println("Error al leer " + carpeta + ": " + e.getMessage());
        }
    }

    // Leo los numeros del archivo de texto, si no existe regreso null.
    private static int[] leerNumeros(String carpeta, String archivo) {
        InputStream in = Animacion.class.getResourceAsStream("/Sprites/" + carpeta + "/" + archivo);
        if (in == null) return null;
        List<Integer> lista = new ArrayList<>();
        try (Scanner sc = new Scanner(in)) {
            while (sc.hasNextInt()) lista.add(sc.nextInt());
        }
        int[] r = new int[lista.size()];
        for (int i = 0; i < r.length; i++) r[i] = lista.get(i);
        return r;
    }

    public boolean estaCargada() { return cuadros.length > 0; }
    public int getDuracion() { return duracion; }

    // Saco la imagen que toca mostrar segun el tiempo y vuelvo a empezar cuando termina.
    public BufferedImage getCuadro(int milisegundos) {
        return cuadros[indice(milisegundos)];
    }

    private int indice(int milisegundos) {
        int t = milisegundos % duracion;
        int i = cuadros.length - 1;
        while (i > 0 && inicio[i] > t) i--;
        return i;
    }

    // Dibujo la imagen poniendo los pies en la posicion indicada.
    public void dibujar(Graphics2D g, int milisegundos, int centroX, int baseY) {
        dibujar(g, milisegundos, centroX, baseY, 0);
    }

    // Aqui puedo ponerle el brillo blanco de cuando recibe daño.
    public void dibujar(Graphics2D g, int milisegundos, int centroX, int baseY, float destello) {
        dibujar(g, milisegundos, centroX, baseY, destello, 0);
    }

    // Tambien puedo ponerle brillo amarillo, con 0 no hay brillo y con 1 esta al maximo.
    public void dibujar(Graphics2D g, int milisegundos, int centroX, int baseY, float destello, float amarillo) {
        int i = indice(milisegundos);
        int x = centroX - anclaX, y = baseY - anclaY;
        g.drawImage(cuadros[i], x, y, null);

        if (amarillo > 0) {
            if (amarillos == null) amarillos = new BufferedImage[cuadros.length];
            if (amarillos[i] == null) amarillos[i] = silueta(cuadros[i], new Color(255, 240, 80));
            encima(g, amarillos[i], x, y, amarillo);
        }
        if (destello > 0) {
            if (blancos == null) blancos = new BufferedImage[cuadros.length];
            if (blancos[i] == null) blancos[i] = silueta(cuadros[i], Color.WHITE);
            encima(g, blancos[i], x, y, destello);
        }
    }

    private static void encima(Graphics2D g, BufferedImage img, int x, int y, float fuerza) {
        Composite antes = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(fuerza, 1f)));
        g.drawImage(img, x, y, null);
        g.setComposite(antes);
    }

    // Pinto una copia del personaje de un solo color y la guardo para usarla despues.
    private static BufferedImage silueta(BufferedImage c, Color color) {
        BufferedImage b = new BufferedImage(c.getWidth(), c.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = b.createGraphics();
        g.drawImage(c, 0, 0, null);
        g.setComposite(AlphaComposite.SrcAtop); // Solo pinto donde hay imagen y no el fondo transparente
        g.setColor(color);
        g.fillRect(0, 0, c.getWidth(), c.getHeight());
        g.dispose();
        return b;
    }

    // Aqui preparo las imagenes antes de usarlas.
    private void agregarCuadro(BufferedImage original, int ms) {
        if (escala < 0) {
            // Busco donde empieza y termina el personaje sin contar lo transparente.
            int[] caja = cajaVisible(original);
            int altoPersonaje = Math.max(caja[3] - caja[1], 1);
            escala = alto / (double) altoPersonaje;
            anclaX = (int) Math.round((caja[0] + caja[2]) / 2.0 * escala);
            anclaY = (int) Math.round(caja[3] * escala);
        }
        int w = Math.max((int) Math.round(original.getWidth() * escala), 1);
        int h = Math.max((int) Math.round(original.getHeight() * escala), 1);
        lista.add(escalar(original, w, h));
        tiempos.add(ms);
    }

    private void terminar() {
        cuadros = lista.toArray(new BufferedImage[0]);
        inicio = new int[cuadros.length];
        int total = 0;
        for (int i = 0; i < cuadros.length; i++) {
            inicio[i] = total;
            total += tiempos.get(i);
        }
        duracion = Math.max(total, 1);
        lista.clear();
    }

    // Saco los cuatro bordes de la parte visible de la imagen.
    private static int[] cajaVisible(BufferedImage img) {
        int x1 = img.getWidth(), y1 = img.getHeight(), x2 = 0, y2 = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if ((img.getRGB(x, y) >>> 24) > 20) {
                    if (x < x1) x1 = x;
                    if (y < y1) y1 = y;
                    if (x + 1 > x2) x2 = x + 1;
                    if (y + 1 > y2) y2 = y + 1;
                }
            }
        }
        if (x2 == 0) return new int[]{0, 0, img.getWidth(), img.getHeight()};
        return new int[]{x1, y1, x2, y2};
    }

    // Reduzco la imagen poco a poco para que no se vea tan pixeleada.
    private static BufferedImage escalar(BufferedImage img, int anchoFinal, int altoFinal) {
        BufferedImage actual = img;
        int w = img.getWidth(), h = img.getHeight();
        do {
            if (w / 2 >= anchoFinal && h / 2 >= altoFinal) { w /= 2; h /= 2; }
            else { w = anchoFinal; h = altoFinal; }
            BufferedImage sig = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = sig.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(actual, 0, 0, w, h, null);
            g.dispose();
            actual = sig;
        } while (w != anchoFinal || h != altoFinal);
        return actual;
    }

    // Aqui leo las imagenes que vienen dentro de un GIF.
    private void leerGif(URL ruta) throws Exception {
        ImageReader lector = ImageIO.getImageReadersByFormatName("gif").next();
        try (InputStream in = ruta.openStream();
             ImageInputStream stream = ImageIO.createImageInputStream(in)) {
            lector.setInput(stream);
            int total = lector.getNumImages(true);

            Node pantalla = buscar(lector.getStreamMetadata()
                    .getAsTree("javax_imageio_gif_stream_1.0"), "LogicalScreenDescriptor");
            int ancho = numero(pantalla, "logicalScreenWidth");
            int altoGif = numero(pantalla, "logicalScreenHeight");

            // Armo cada imagen completa porque algunos GIF solo guardan la parte que cambia.
            BufferedImage lienzo = new BufferedImage(ancho, altoGif, BufferedImage.TYPE_INT_ARGB);

            for (int i = 0; i < total; i++) {
                BufferedImage parte = lector.read(i);
                IIOMetadata meta = lector.getImageMetadata(i);
                Node raiz = meta.getAsTree("javax_imageio_gif_image_1.0");
                Node desc = buscar(raiz, "ImageDescriptor");
                Node control = buscar(raiz, "GraphicControlExtension");

                int x = numero(desc, "imageLeftPosition");
                int y = numero(desc, "imageTopPosition");
                String desecho = control != null ? texto(control, "disposalMethod") : "none";
                int retraso = control != null ? numero(control, "delayTime") * 10 : 100;
                if (retraso <= 10) retraso = 100; // Si el retraso es muy chico uso 100 milisegundos, como suelen hacer los navegadores

                BufferedImage antes = "restoreToPrevious".equals(desecho) ? copiar(lienzo) : null;

                Graphics2D g = lienzo.createGraphics();
                g.drawImage(parte, x, y, null);
                g.dispose();

                agregarCuadro(lienzo, retraso);

                if ("restoreToBackgroundColor".equals(desecho)) {
                    Graphics2D b = lienzo.createGraphics();
                    b.setComposite(AlphaComposite.Clear);
                    b.fillRect(x, y, parte.getWidth(), parte.getHeight());
                    b.dispose();
                } else if (antes != null) {
                    lienzo = antes;
                }
            }
        } finally {
            lector.dispose();
        }
    }

    private static BufferedImage copiar(BufferedImage img) {
        BufferedImage c = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = c.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return c;
    }

    private static Node buscar(Node raiz, String nombre) {
        for (Node n = raiz.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n.getNodeName().equals(nombre)) return n;
        }
        return null;
    }

    private static String texto(Node n, String atributo) {
        Node a = n.getAttributes().getNamedItem(atributo);
        return a != null ? a.getNodeValue() : "";
    }

    private static int numero(Node n, String atributo) {
        String t = texto(n, atributo);
        return t.isEmpty() ? 0 : Integer.parseInt(t);
    }
}