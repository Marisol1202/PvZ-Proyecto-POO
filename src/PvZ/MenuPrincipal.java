package PvZ;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.util.prefs.Preferences;

// Aqui manejo todo lo que sale en el menu principal antes de jugar.
// El cielo, las nubes, el LIIET y los botones son imagenes por separado. Tambien guardo el nombre del jugador.
// Cuando le damos a Start Adventure sale la mano y empieza el sonido antes de entrar al nivel.
public class MenuPrincipal {
    private static final int ANCHO = Juego.ANCHO, ALTO = Juego.ALTO;
    private static final int TOTAL_FOTOGRAMAS = 97;
    // Tiempo que dura el sonido de Start Adventure.
    private static final long DURACION_MANO_NS = 5_201_270_833L;
    // La mano tiene que terminar de salir antes de que termine la musica.
    private static final long DURACION_MOVIMIENTO_NS = 2_600_000_000L;
    private final Rectangle aventura = new Rectangle(778, 82, 367, 160);
    private final Rectangle opciones = new Rectangle(933, 475, 117, 109);
    private final Rectangle salir = new Rectangle(1106, 486, 94, 105);
    private final Rectangle cambiar = new Rectangle(36, 132, 320, 62);
    private final Preferences preferencias = Preferences.userNodeForPackage(MenuPrincipal.class);
    private String nombre = preferencias.get("jugador", "");
    private final BufferedImage cielo = escalarImagen(cargar("cielo"), ANCHO, ALTO), arbol = cargar("arbol"), lapida = cargar("lapida"),
        pasto = cargar("pasto"), liiet = cargar("liiet"), inicio = cargar("inicio"), inicioHover = cargar("inicio_hover"),
        letrero = cargar("nombre"), cambio = cargar("cambiar"), cambioHover = cargar("cambiar_hover"),
        opt = cargar("opciones"), optHover = cargar("opciones_hover"),
        quit = cargar("salir"), quitHover = cargar("salir_hover");
    private final BufferedImage escenario;
    private final BufferedImage[] mano = new BufferedImage[TOTAL_FOTOGRAMAS];
    private final BufferedImage[] nubes = {cargar("nube_1"), cargar("nube_2"), cargar("nube_3"), cargar("nube_2"), cargar("nube_1")};
    private final double[] nubeX = {-180, 185, 505, 875, 1200};
    private final int[] nubeY = {50, 135, 84, 170, 24};
    private final int[] nubeAncho = {185, 260, 120, 205, 150};
    private final double[] nubeVelocidad = {10, 16, 7, 12, 9};
    private long ultimoTick;
    private int fotograma = -1;
    private long inicioAnimacion;
    private Runnable alTerminar;

    public MenuPrincipal() {
        for (int i = 0; i < mano.length; i++) {
            mano[i] = escalarImagen(cargar(String.format("mano_%02d", i+1)), 408, 385);
        }
        for (int i = 0; i < nubes.length; i++) {
            int h=(int)Math.round(nubeAncho[i]*nubes[i].getHeight()/(double)nubes[i].getWidth());
            nubes[i]=escalarImagen(nubes[i],nubeAncho[i],h);
        }
        // El fondo siempre es el mismo, asi que lo dejo armado desde aqui y las nubes se mueven aparte.
        escenario = new BufferedImage(ANCHO, ALTO, BufferedImage.TYPE_INT_ARGB);
        Graphics2D e = escenario.createGraphics();
        e.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        // El LIIET que usamos ya tiene su calle y su pasto.
        // No pongo el pasto viejo porque se veian dos calles encima de la otra.
        int anchoLiiet = 820;
        int altoLiiet = (int)Math.round(anchoLiiet * liiet.getHeight() / (double)liiet.getWidth());
        imagen(e, liiet, 65, 676 - altoLiiet, anchoLiiet, altoLiiet);
        imagen(e,arbol,0,0,470,657);
        imagen(e,lapida,417,45,800,612);
        imagen(e,pasto,-8,584,272,72); imagen(e,pasto,220,610,180,47);
        e.dispose();
    }
    private static BufferedImage escalarImagen(BufferedImage original,int ancho,int alto) {
        BufferedImage resultado=new BufferedImage(ancho,alto,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=resultado.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(original,0,0,ancho,alto,null);
        g.dispose();
        return resultado;
    }
    private static BufferedImage cargar(String nombre) {
        try { return ImageIO.read(MenuPrincipal.class.getResource("/Sprites/Menu/" + nombre + ".png")); }
        catch (Exception e) { throw new IllegalStateException("Falta el sprite de menú: " + nombre, e); }
    }
    private double escala() { return Math.min(Juego.ANCHO/(double)ANCHO, Juego.ALTO/(double)ALTO); }
    private double origenX() { return (Juego.ANCHO-ANCHO*escala())/2; }
    private double origenY() { return (Juego.ALTO-ALTO*escala())/2; }
    private Point punto(int x,int y) { return new Point((int)Math.floor((x-origenX())/escala()),(int)Math.floor((y-origenY())/escala())); }
    public boolean animando() { return fotograma >= 0; }
    public boolean sobreBoton(int x,int y) {
        Point p=punto(x,y); return !animando() && (aventura.contains(p)||opciones.contains(p)||salir.contains(p)||cambiar.contains(p));
    }
    // Aqui se actualiza el menu varias veces por segundo aunque aun no estemos jugando.
    public void actualizar() {
        long ahora = System.nanoTime();
        double dt = ultimoTick == 0 ? 0.016 : Math.min(0.05, (ahora - ultimoTick) / 1_000_000_000.0);
        ultimoTick = ahora;
        for (int i = 0; i < nubes.length; i++) {
            nubeX[i] -= nubeVelocidad[i] * dt;
            if (nubeX[i] < -nubeAncho[i] - 35) nubeX[i] = ANCHO + 35;
        }
        if (!animando()) return;
        // Empiezo a contar el tiempo desde que suena el audio para que la mano no salga antes.
        if (inicioAnimacion == 0) return;
        long transcurrido = Math.max(0L, ahora - inicioAnimacion);
        fotograma = (int)Math.min(mano.length - 1,
            transcurrido * (mano.length - 1) / DURACION_MOVIMIENTO_NS);
        if (transcurrido < DURACION_MANO_NS) return;
        Runnable accion = alTerminar;
        fotograma = -1; inicioAnimacion = 0; alTerminar = null;
        if (accion != null) accion.run();
    }
    private void imagen(Graphics2D g,BufferedImage i,int x,int y,int w,int h) { g.drawImage(i,x,y,w,h,null); }
    public void dibujar(Graphics2D g, int x, int y) {
        g.setColor(new Color(13,24,23)); g.fillRect(0,0,Juego.ANCHO,Juego.ALTO);
        Graphics2D m=(Graphics2D)g.create();
        m.translate(origenX(),origenY()); m.scale(escala(),escala()); m.clipRect(0,0,ANCHO,ALTO);
        m.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        m.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        m.drawImage(cielo,0,0,null);
        // Muevo las nubes a un lado y cuando se salen de la pantalla las regreso del otro lado.
        for (int i = 0; i < nubes.length; i++) {
            AffineTransform posicion = AffineTransform.getTranslateInstance(nubeX[i], nubeY[i]);
            m.drawImage(nubes[i], posicion, null);
        }
        // Aqui dibujo las imagenes del menu en el espacio que ocupa el juego.
        m.drawImage(escenario,0,0,null);
        Point p=punto(x,y);
        imagen(m,aventura.contains(p)||animando()?inicioHover:inicio,aventura.x,aventura.y,aventura.width,aventura.height);
        imagen(m,letrero,36,-5,320,140);
        imagen(m,cambiar.contains(p)&&!animando()?cambioHover:cambio,cambiar.x,cambiar.y,cambiar.width,cambiar.height);
        // Estos son los textos que van encima de los botones de abajo.
        imagen(m,opciones.contains(p)&&!animando()?optHover:opt,955,531,82,31);
        imagen(m,salir.contains(p)&&!animando()?quitHover:quit,1129,539,49,28);
        if (!nombre.isBlank()) {
            int tam=19;
            do {m.setFont(new Font("Serif",Font.BOLD,tam--));} while(m.getFontMetrics().stringWidth(nombre)>235 && tam>10);
            int tx=196-m.getFontMetrics().stringWidth(nombre)/2;
            m.setColor(new Color(55,40,28));m.drawString(nombre,tx+1,99);
            m.setColor(new Color(255,245,192));m.drawString(nombre,tx,98);
        }
        if (animando()) m.drawImage(mano[fotograma],410,281,null);
        m.dispose();
    }
    private void etiqueta(Graphics2D g,String texto,int x,int y,int tam,boolean hover) {
        Graphics2D t=(Graphics2D)g.create();
        t.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        t.setFont(new Font("Serif",Font.BOLD,tam));
        t.setColor(hover ? new Color(46,150,16) : new Color(58,62,48));
        t.drawString(texto,x-t.getFontMetrics().stringWidth(texto)/2,y);
        t.dispose();
    }
    // Aqui pido el nombre y lo guardo para que salga cuando volvamos a abrir el juego.
    public void cambiarNombre(Component padre) {
        if (animando()) return;
        String nuevo=JOptionPane.showInputDialog(padre,"Escribe tu nombre:",nombre);
        if(nuevo!=null&&!nuevo.trim().isEmpty()) {nombre=nuevo.trim(); if(nombre.length()>28) nombre=nombre.substring(0,28); preferencias.put("jugador",nombre);}
    }
    public void iniciar(Component padre,Runnable accion,AudioJuego audio) {
        if(animando()) return;
        if(nombre.isBlank()) cambiarNombre(padre);
        if(!nombre.isBlank()) {
            fotograma=0;
            inicioAnimacion=0;
            alTerminar=accion;
            audio.iniciarAventura(instante -> inicioAnimacion = instante);
        }
    }
    // Reviso en que parte del menu le dimos clic para saber que opcion ejecutar.
    public void clic(Component padre,int x,int y,Runnable iniciar,AudioJuego audio) {
        if(animando()) return; // Si ya empezo la animacion no dejo que se vuelva a iniciar.
        Point p=punto(x,y);
        if(aventura.contains(p)) iniciar(padre,iniciar,audio);
        else if(cambiar.contains(p)) cambiarNombre(padre);
        else if(opciones.contains(p)) {
            JSlider musica=new JSlider(0,100,audio.getVolumenMusica());
            JSlider efectos=new JSlider(0,100,audio.getVolumenEfectos());
            musica.addChangeListener(e->audio.setVolumenMusica(musica.getValue()));
            efectos.addChangeListener(e->audio.setVolumenEfectos(efectos.getValue()));
            JPanel panel=new JPanel(new GridLayout(0,1));panel.add(new JLabel("Music"));panel.add(musica);panel.add(new JLabel("Sound FX"));panel.add(efectos);
            JOptionPane.showMessageDialog(padre,panel,"Options",JOptionPane.PLAIN_MESSAGE);
        } else if(salir.contains(p)&&JOptionPane.showConfirmDialog(padre,"¿Salir del juego?","Quit",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) System.exit(0);
    }
}
