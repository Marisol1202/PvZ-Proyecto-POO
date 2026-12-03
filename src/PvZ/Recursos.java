package PvZ;

import java.awt.Image;
import java.awt.Toolkit;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

// Aqui cargo las imagenes que estan dentro de la carpeta Sprites.
// Si no encuentro el archivo regreso null para que el juego pueda seguir funcionando.
public class Recursos {

    // Este metodo lo uso para cargar imagenes fijas como fondo.png.
    public static Image cargar(String nombre) {
        try {
            URL ruta = Recursos.class.getResource("/Sprites/" + nombre);
            if (ruta == null) {
                System.out.println("No se encontró: Sprites/" + nombre);
                return null;
            }
            return ImageIO.read(ruta);
        } catch (Exception e) {
            System.out.println("Error al cargar " + nombre + ": " + e.getMessage());
            return null;
        }
    }

    // Para los GIF uso ImageIcon porque ImageIO solo lee la primera imagen.
    public static Image cargarGif(String nombre) {
        URL ruta = Recursos.class.getResource("/Sprites/" + nombre);
        if (ruta == null) {
            System.out.println("No se encontró: Sprites/" + nombre);
            return null;
        }
        return new ImageIcon(ruta).getImage();
    }

    // Este metodo hace una copia nueva del GIF.
    // Sirve si quiero empezar la animacion de una planta sin afectar a las demas.
    public static Image cargarGifNuevo(String nombre) {
        URL ruta = Recursos.class.getResource("/Sprites/" + nombre);
        if (ruta == null) {
            System.out.println("No se encontró: Sprites/" + nombre);
            return null;
        }
        return new ImageIcon(Toolkit.getDefaultToolkit().createImage(ruta)).getImage();
    }
}