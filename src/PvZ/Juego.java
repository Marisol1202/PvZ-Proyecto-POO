package PvZ;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

// Esta es la clase principal donde manejo la partida, aqui se conectan todas las demas clases.
// Tengo una matriz para las plantas y listas para los zombies, guisantes y soles que van apareciendo.
// En vez de poner aqui lo que hace cada planta, llamo actualizar y cada planta hace lo que le toca.
// Aqui tambien manejo los clics, las rondas, el menu y cuando se gana o pierde.
public class Juego extends JPanel implements ActionListener {

    // Medidas de la pantalla del juego.
    public static final int ANCHO = 1217;
    public static final int ALTO = 657;

    // Aqui pongo las medidas y la posicion del jardin para saber donde puedo plantar.
    public static final int FILAS = 5;
    public static final int COLUMNAS = 9;
    public static final int IZQ = 220; // Donde empieza el jardin de izquierda a derecha
    public static final int ARRIBA = 170; // Donde empieza el jardin de arriba hacia abajo
    public static final int CELDA_ANCHO = 72;
    public static final int CELDA_ALTO = 86;
    public static final int FIN_PASTO = IZQ + COLUMNAS * CELDA_ANCHO;

    private static final int ALTO_BARRA = 110;
    private int siguienteSolCielo = 300; // El primer sol del cielo aparece a los 5 segundos
    public static final int SOL_META_X = (int)((265 + 53) / 1.62); // Posicion del contador al que mando el sol cuando lo recogemos
    public static final int SOL_META_Y = (int)((99 + 35) / 1.24);
    private static final int[] POS_X = {118, 202, 286, 370};
    private static final int ANCHO_TARJETA = 76;
    private final Image marcoSemilla = Recursos.cargar("UI/tarjeta.png");
    private final Image[] arteTarjetas = {Recursos.cargar("UI/guisante.png"), Recursos.cargar("UI/girasol.png"), Recursos.cargar("plantas/Nuez.png"), Recursos.cargar("plantas/Mina.png")};
    private int avisoHorda;
    private int derrotaFrames;
    // 0 = nota en el pasto, 1 = suena la victoria, 2 = se muestra la carta.
    private int faseVictoria, framesVictoria;
    private double notaX, notaY;
    private final Image notaDrop=Recursos.cargar("UI/VictoryDrop.png"), notaCarta=Recursos.cargar("UI/VictoryLetter.png"), notaTitulo=Recursos.cargar("UI/VictoryTitle.png"), notaBoton=Recursos.cargar("UI/VictoryButton.png");
    private static final int NOTA_W=118, NOTA_H=60, BOTON_V_X=459, BOTON_V_Y=535, BOTON_V_W=299, BOTON_V_H=65;
    private int notaPantallaX(){return Math.max(12,Math.min(ANCHO-NOTA_W-12,(int)Math.round(notaX*ZOOM_X-camaraX)-NOTA_W/2));}
    private int notaPantallaY(){return Math.max(ALTO_BARRA+50,Math.min(ALTO-NOTA_H-12,(int)Math.round(notaY*ZOOM_Y-CAMARA_JUEGO_Y)-NOTA_H/2));}
    private boolean sobreNota(int x,int y){return dentro(x,y,notaPantallaX(),notaPantallaY(),NOTA_W,NOTA_H);}

    private int primerZombieVisible=-1, segundaVisible=-1, finalVisible=-1;
    private Zombie zombieDerrota, banderaSegunda, banderaFinal;
    private int etapaDerrota, faseDerrota;
    private float puertaAbierta;
    private final Image interiorCasa=Recursos.cargar("UI/DoorOpen.png");
    private final Image barraProgresoNueva=Recursos.cargar("UI/ProgressBase.png"), banderaNueva=Recursos.cargar("UI/ProgressFlag.png"), hugeWave=Recursos.cargar("UI/HugeWave.png"), gameOver=Recursos.cargar("UI/GameOver.png");
    private final Image botonMenu=Recursos.cargar("Pausa/menu.png"), botonMenuHover=Recursos.cargar("Pausa/menu_hover.png"), panelPausa=Recursos.cargar("Pausa/panel.png"), panelHover=Recursos.cargar("Pausa/panel_hover.png"), perilla=Recursos.cargar("Pausa/perilla.png");
    private static final int PX=379,PY=55,PW=459,PH=522;
    private int sliderPausa=-1;
    private int px(double f){return PX+(int)(PW*f);}
    private int py(double f){return PY+(int)(PH*f);}
    private boolean zonaPausa(int x,int y,double x0,double y0,double x1,double y1){return x>=px(x0)&&x<=px(x1)&&y>=py(y0)&&y<=py(y1);}
    private void moverSlider(int x){int v=(int)Math.round(100.0*(x-px(.485))/(px(.78)-px(.485)));v=Math.max(0,Math.min(100,v));if(sliderPausa==0)audio.setVolumenMusica(v);else if(sliderPausa==1)audio.setVolumenEfectos(v);repaint();}
    // Aqui reviso que boton del menu de pausa se presiono.
    private void clicPausa(int x,int y){
        if(zonaPausa(x,y,.45,.255,.81,.318)){sliderPausa=0;moverSlider(x);return;}
        if(zonaPausa(x,y,.45,.318,.81,.375)){sliderPausa=1;moverSlider(x);return;}
        if(zonaPausa(x,y,.27,.58,.75,.665)){sonido("clic");nuevaPartida();return;}
        if(zonaPausa(x,y,.27,.67,.75,.755)){sonido("clic");volverMenu();return;}
        if(zonaPausa(x,y,.11,.80,.89,.96)){sonido("clic");alternarPausa();}
    }
    private void dibujarPausa(Graphics2D g){
        g.setColor(new Color(0,0,0,145));g.fillRect(0,0,ANCHO,ALTO);
        g.drawImage(panelPausa,PX,PY,PW,PH,null);
        if(panelHover!=null){double[][] zonas={{.27,.58,.75,.665},{.27,.67,.75,.755},{.11,.80,.89,.96}};for(double[] z:zonas)if(zonaPausa(mouseX,mouseY,z[0],z[1],z[2],z[3])){Graphics2D h=(Graphics2D)g.create();h.clipRect(px(z[0]),py(z[1]),px(z[2])-px(z[0]),py(z[3])-py(z[1]));h.drawImage(panelHover,PX,PY,PW,PH,null);h.dispose();}}
        int[] v={audio.getVolumenMusica(),audio.getVolumenEfectos()};double[] y={.286,.340};for(int i=0;i<2;i++){int x=px(.485+(v[i]/100.0)*(.78-.485));g.drawImage(perilla,x-8,py(y[i])-10,16,22,null);}
    }
    private static final int[] COSTOS = {Lanzaguisantes.COSTO, Girasol.COSTO, Nuez.COSTO, Mina.COSTO};
    private static final int[] RECARGAS = {Lanzaguisantes.RECARGA, Girasol.RECARGA, Nuez.RECARGA, Mina.RECARGA};
    private static final String[] ICONOS = {
        "plantas/Lanzaguisantes.png", "plantas/Girasol.png", "plantas/Nuez.png", "plantas/Mina.png"
    };
    

    // Muevo la vista del jardin sin cambiar la posicion real de las plantas y zombies.
    private static final double ZOOM_X = 1.62;
    private static final double ZOOM_Y = 1.24;
    private static final double CAMARA_JUEGO_X = 265;
    private static final double CAMARA_JUEGO_Y = 99;
    private static final double CAMARA_ZOMBIES_X = ANCHO * ZOOM_X - ANCHO;
    private double camaraX = CAMARA_JUEGO_X;
    private boolean enIntro = false;
    private long inicioIntro;
    private String textoIntro = "";
    private static final double INICIO_LETRAS = 4.50;
    // Tiempos del sonido para hacer que las letras aparezcan cuando toca.
    private static final double TIEMPO_SET = 0.60;
    private static final double TIEMPO_PLANT = 1.20;
    private static final double FIN_LETRAS = 1.80;
    private long inicioLetras;
    private int frameLetras = -1;
    private boolean sonidoLetrasIniciado;
    private final Image[] spritesIntro = {
        Recursos.cargar("Intro/StartReady.png"),
        Recursos.cargar("Intro/StartSet.png"),
        Recursos.cargar("Intro/StartPlant.png")
    };
    private final List<Zombie> zombiesIntro = new ArrayList<>();
    private final double[] posicionesIntro = {925, 1040, 1120, 970, 1090, 1150, 930, 980};

    private final Planta[][] tablero = new Planta[FILAS][COLUMNAS];
    private final List<Zombie> zombies = new ArrayList<>();
    private final List<Proyectil> proyectiles = new ArrayList<>();
    private final List<Proyectil> nuevosProyectiles = new ArrayList<>();
    private final List<Sol> listaSoles = new ArrayList<>();
    private final Random random = new Random();
    private final Timer timer = new Timer(16, this); // Pide actualizar el juego cada 16 milisegundos, casi 60 veces por segundo
    private Image fondo;
    private final Image[] iconos = new Image[4]; // Imagenes que aparecen en el mouse al elegir una planta

    private final int[] recargaRestante = new int[4]; // Cuantas vueltas faltan para poder comprar otra planta del mismo tipo

    private final Pala pala = new Pala();
    private static final int PALA_X = 660;
    private static final int PALA_W = 100;
    private final Image barraHUD = Recursos.cargar("UI/barra.png");
    private final Image cabezaProgreso = Recursos.cargar("UI/Zombie_head.png");
    private final Image banderaProgreso = Recursos.cargar("UI/Zombie_flag1.png");
    private final Image finalWave = Recursos.cargar("UI/FinalWave.png");
    private int siguienteGrunido;
    private java.awt.Cursor cursorOculto;
    private final Podadora[] podadoras = new Podadora[FILAS];
    private final AudioJuego audio = new AudioJuego();
    private final MenuPrincipal menuPrincipal = new MenuPrincipal();
    private Oleada oleada;
    private boolean menu = true, pausa, victoria;
    private int derrotados;
    private boolean colocando = false; // Si es true tengo una planta agarrada con el mouse
    private int mouseX, mouseY;

    private int soles = 100; // Empezamos con 100 soles para comprar defensas
    private int seleccion = 1; // 1 guisante, 2 girasol, 3 nuez, 4 papa
    private int ticks = 0;
    private long relojSimulacion;
    private double acumulador;
    private boolean avisoAwooga;
    public static final double PASO=1.0/60.0;
    public int msPaso(){return ticks%3==0?16:17;}
    public static double xAparicionZombie(){return (ANCHO+CAMARA_JUEGO_X)/ZOOM_X+22;}
    private boolean terminado = false;

    public Juego() {
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setFocusable(true);
        cargarFondo();
        cargarIconos();
        reiniciarDatos();

        // Cargo las animaciones desde el inicio para que no se trabe al poner la primera planta.
        Lanzaguisantes.precargar();
        Girasol.precargar();
        Nuez.precargar();
        Mina.precargar();
        Sol.precargar();
        Proyectil.precargar();
        Zombie.precargar();

        addMouseListener(new MouseAdapter() {
            @Override public void mouseReleased(MouseEvent e){sliderPausa=-1;}
            @Override
            public void mouseExited(MouseEvent e) {
                mouseX = -1; mouseY = -1;
                setCursor(java.awt.Cursor.getDefaultCursor());
            }
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                mouseX = e.getX();
                mouseY = e.getY();
                if (!menu && enIntro) return;
                if (SwingUtilities.isLeftMouseButton(e) && (menu || pausa || terminado || mouseY < ALTO_BARRA && (mouseX < 760 || mouseX >= 1045))) {
                    clic(mouseX, mouseY);
                    repaint();
                    return;
                }
                if (menu || pausa || terminado) return;
                if (SwingUtilities.isRightMouseButton(e)) {
                    pala.cancelar();
                    colocando = false; actualizarCursor(); // Con clic derecho suelto lo que tenia seleccionado
                } else if (SwingUtilities.isLeftMouseButton(e) &&
                        (pala.estaSeleccionada() || !recogerSol(mundoX(e.getX()), mundoY(e.getY())))) {
                    clic(e.getX(), e.getY()); // Si no recogimos un sol reviso en que otra cosa dimos clic
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
                actualizarCursor();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
                if(pausa && sliderPausa>=0)moverSlider(mouseX);
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                char c = e.getKeyChar();
                if (c == 'm' || c == 'M') { audio.alternar(); repaint(); return; }
                if (terminado) return;
                if (menu || terminado) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) { if (menu) menuPrincipal.iniciar(Juego.this, Juego.this::nuevaPartida, audio); else nuevaPartida(); }
                    return;
                }
                if (enIntro) return;
                if (c == 'p' || c == 'P' || (pausa && e.getKeyCode()==KeyEvent.VK_ESCAPE)) { alternarPausa(); return; }
                if (pausa) return;
                if (c >= '1' && c <= '4') {
                    tomarPlanta(c - '0');
                } else if (c == '5' && !terminado) {
                    tomarPala();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    pala.cancelar();
                    colocando = false; actualizarCursor();
                }
            }
        });
    }

    private void cargarIconos() {
        for (int i = 0; i < ICONOS.length; i++) {
            Image img = Recursos.cargar(ICONOS[i]);
            if (img != null) {
                iconos[i] = escalar(img, 64);
            }
        }
    }

    // Cambio el tamaño de la imagen una sola vez para no hacerlo a cada rato.
    private static Image escalar(Image img, int ancho) {
        int alto = img.getHeight(null) * ancho / img.getWidth(null);
        BufferedImage chica = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = chica.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img, 0, 0, ancho, alto, null);
        g.dispose();
        return chica;
    }

    // Aqui selecciono una planta si tengo los soles que cuesta.
    private void tomarPlanta(int tipo) {
        if (soles >= COSTOS[tipo - 1] && recargaRestante[tipo - 1] == 0) {
            pala.cancelar();
            seleccion = tipo;
            colocando = true;
            sonido("semilla"); actualizarCursor();
        } else sonido("buzzer");
    }

    private void tomarPala() {
        colocando = false;
        if (pala.estaSeleccionada()) pala.cancelar();
        else { pala.seleccionar(); sonido("semilla"); }
        actualizarCursor();
    }

    private void cargarFondo() {
        fondo = Recursos.cargar("fondo_noche.png");
    }

    public void iniciar() {
        requestFocusInWindow();
        timer.start();
        audio.musica("menu");
    }

    // Con la posicion x del mouse saco la columna en la que quiero plantar.
    public static int columnaDe(double x) {
        return (int) Math.floor((x - IZQ) / CELDA_ANCHO);
    }

    // Aqui empieza lo que se repite durante toda la partida.
    @Override
    // El Timer llama este metodo. Voy contando el tiempo para actualizar el juego y luego pedir que se dibuje.
    public void actionPerformed(ActionEvent e) {
        long ahora=System.nanoTime();
        double dt=relojSimulacion==0?PASO:Math.min(.25,(ahora-relojSimulacion)/1e9);
        relojSimulacion=ahora;
        if (menu) { acumulador=0; menuPrincipal.actualizar(); }
        else if (enIntro) { acumulador=0; actualizarIntro(); }
        else if (!pausa && !terminado) {
            acumulador+=dt;
            while(acumulador>=PASO && !pausa && !terminado){actualizar();acumulador-=PASO;}
        } else if(terminado && !victoria) {
            acumulador+=dt;
            while(acumulador>=PASO && terminado && !victoria){acumulador-=PASO;actualizarDerrota();}
        } else if(terminado && victoria){
            acumulador+=dt;
            while(acumulador>=PASO){acumulador-=PASO;framesVictoria++;if(faseVictoria==1 && framesVictoria>=267){faseVictoria=2;sonido("victorypickup");}}
        } else { acumulador=0; }
        repaint();
    }

    // Cada vuelta de la simulacion representa 1/60 de segundo.
    // Primero saco soles y zombies, actualizo lo que hay y despues reviso si murieron o toca otra ronda.
    private void actualizar() {
        ticks++;
        if (avisoHorda > 0) { avisoHorda--; if(avisoHorda==200 && oleada.getNumero()==Oleada.TOTAL) sonido("finalwave"); }
        if (ticks >= siguienteGrunido && zombies.stream().anyMatch(z -> z.estaVivo() && z.getX() <= FIN_PASTO+20)) {
            sonidoAleatorio("zombie1","zombie2","zombie3","zombie4","zombie5","zombie6","grunido7","grunido8","sukhbir1","sukhbir2","sukhbir3","sukhbir4","sukhbir5","sukhbir6");
            siguienteGrunido = ticks + 240 + random.nextInt(300);
        }

        for (int i = 0; i < recargaRestante.length; i++) {
            if (recargaRestante[i] > 0) recargaRestante[i]--;
        }

        if (ticks >= siguienteSolCielo) {
            listaSoles.add(Sol.delCielo(random));
            double intervalo=Math.min(12.0,8.0+ticks/60.0/65.0)+random.nextDouble()-0.5;
            siguienteSolCielo=ticks+(int)(intervalo*60);
        }
        if (!avisoAwooga && oleada.getNumero()==1 && oleada.faltaParaPrimero() <= 251) {
            avisoAwooga=true; sonido("awooga");
        }

        Zombie nuevo = oleada.actualizar(random);
        if (nuevo != null) {
            zombies.add(nuevo);
            if(nuevo instanceof ZombieBandera){ if(oleada.getNumero()==2)banderaSegunda=nuevo; else banderaFinal=nuevo; sonido("sirena"); }
        }

        // Aunque la matriz sea de Planta puedo guardar girasoles, nueces, papas y lanzaguisantes.
        // Al llamar actualizar cada uno hace lo suyo, este es el ejemplo de polimorfismo.
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                if (tablero[f][c] != null) {
                    tablero[f][c].actualizar(this);
                }
            }
        }
        for (Zombie z : zombies) {
            z.actualizar(this); if(z.estaVivo()) {
                z.sonidoEntrada(this);
                if(z.getX() <= (ANCHO+CAMARA_JUEGO_X)/ZOOM_X-5){
                    if(primerZombieVisible<0)primerZombieVisible=ticks;
                    if(z==banderaSegunda && segundaVisible<0)segundaVisible=ticks;
                    if(z==banderaFinal && finalVisible<0)finalVisible=ticks;
                }
            }
            if (terminado) return;
        }
        for (Podadora p : podadoras) p.actualizar(this);
        for (Proyectil p : proyectiles) {
            p.actualizar(this);
        }
        proyectiles.addAll(nuevosProyectiles); // Agrego los guisantes que se acaban de disparar
        nuevosProyectiles.clear();
        for (Sol s : listaSoles) {
            s.actualizar(this);
        }
        listaSoles.removeIf(Sol::estaTerminado);

        // Quito de las listas lo que ya termino de desaparecer.
        int antes = zombies.size();
        zombies.removeIf(z -> {if(!z.debeEliminarse())return false; notaX=z.getX()+25;notaY=z.getY()+45;return true;});
        derrotados += antes - zombies.size();
        proyectiles.removeIf(p -> !p.estaVivo());
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                if (tablero[f][c] != null && !tablero[f][c].estaVivo()) {
                    tablero[f][c] = null;
                }
            }
        }
        // No necesito que se mueran todos para empezar la siguiente ronda.
        // Solo reviso que hayan salido los anteriores y que ya haya pasado el tiempo que le toca.
        if (oleada.agotada() && oleada.getNumero()<Oleada.TOTAL &&
                ticks >= (oleada.getNumero()==1?Oleada.SEGUNDA:Oleada.FINAL)-Oleada.aviso(oleada.getNumero()+1)) {
            oleada = new Oleada(oleada.getNumero()+1);
            avisoHorda=Oleada.aviso(oleada.getNumero());
            sonido("hugewave");
        }
        if(oleada.getNumero()==Oleada.TOTAL && oleada.agotada() && zombies.isEmpty()) {
            terminado=true; victoria=true; faseVictoria=0;framesVictoria=0;colocando=false;pala.cancelar();actualizarCursor();
        }
    }

    // Aqui dejo todo como estaba antes de empezar la partida.
    // Vacio las plantas, zombies y soles, regreso los 100 soles y las cinco podadoras.
    private void reiniciarDatos() {
        for (Planta[] fila : tablero) java.util.Arrays.fill(fila, null);
        java.util.Arrays.fill(recargaRestante, 0);
        zombies.clear(); proyectiles.clear(); nuevosProyectiles.clear(); listaSoles.clear();
        for (int i = 0; i < FILAS; i++) podadoras[i] = new Podadora(i);
        faseVictoria=0;framesVictoria=0;notaX=notaY=0;derrotaFrames=0; etapaDerrota=0; faseDerrota=0; puertaAbierta=0; zombieDerrota=banderaSegunda=banderaFinal=null; primerZombieVisible=segundaVisible=finalVisible=-1; avisoHorda = 0; siguienteGrunido = 300; siguienteSolCielo=300; avisoAwooga=false; acumulador=0; oleada = new Oleada(1); soles = 100; ticks = 0; derrotados = 0;
        terminado = false; victoria = false; pausa = false; colocando = false;
        seleccion = 1; pala.cancelar();
        enIntro = false; textoIntro = ""; zombiesIntro.clear(); camaraX = CAMARA_JUEGO_X;
    }
    public void nuevaPartida() {
        reiniciarDatos(); menu = false;
        setCursor(java.awt.Cursor.getDefaultCursor());
        iniciarIntro(); requestFocusInWindow(); repaint();
    }
    private void volverMenu() {
        reiniciarDatos(); menu = true; actualizarCursor(); audio.musica("menu"); repaint();
    }
    private void alternarPausa() {
        pausa = !pausa; actualizarCursor(); audio.musica(!pausa); if (pausa) audio.efecto("pausa"); repaint();
    }
    public List<Zombie> getZombies() { return new ArrayList<>(zombies); }
    public void sonido(String nombre) { audio.efecto(nombre); }
    public void sonidoAleatorio(String... nombres) { audio.efectoAleatorio(nombres); }
    private void actualizarCursor() {
        if (!menu && !enIntro && !pausa && !terminado && pala.estaSeleccionada() && mouseY >= ALTO_BARRA) {
            try {
                if (cursorOculto == null) cursorOculto = java.awt.Toolkit.getDefaultToolkit().createCustomCursor(new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB),new java.awt.Point(0,0),"pala");
                setCursor(cursorOculto);
                return;
            } catch (RuntimeException ex) { }
        }
        setCursor(java.awt.Cursor.getPredefinedCursor((menu && menuPrincipal.sobreBoton(mouseX,mouseY) || terminado && victoria && (faseVictoria==0 && sobreNota(mouseX,mouseY) || faseVictoria==2 && dentro(mouseX,mouseY,BOTON_V_X,BOTON_V_Y,BOTON_V_W,BOTON_V_H)))?java.awt.Cursor.HAND_CURSOR:java.awt.Cursor.DEFAULT_CURSOR));
    }
    // Reviso si el zombie ya esta tocando la podadora para activarla antes de que llegue a la casa.
    public void comprobarPodadora(Zombie zombie){
        Podadora p=podadoras[zombie.getFila()];
        if(!p.estaUtilizada() && p.toca(zombie)){if(p.activar())sonido("podadora");p.barrer(zombies);}
        if(zombie.estaVivo() && zombie.getX()<IZQ-60)iniciarDerrota(zombie);
    }

    // Aqui reviso los clics de la partida, desde seleccionar una tarjeta hasta plantar o quitar una planta.
    private void clic(int mx, int my) {
        if (menu) { menuPrincipal.clic(this,mx,my,this::nuevaPartida,audio); requestFocusInWindow(); repaint(); return; }
        if (enIntro) return;
        if(pausa && panelPausa!=null){clicPausa(mx,my);return;}
        if(terminado){
            if(victoria && faseVictoria==0 && sobreNota(mx,my)){faseVictoria=1;framesVictoria=0;audio.musica(false);sonido("victoria");actualizarCursor();}
            else if(victoria && faseVictoria==2 && dentro(mx,my,BOTON_V_X,BOTON_V_Y,BOTON_V_W,BOTON_V_H)){volverMenu();}
            return;
        }
        if (menu || pausa || terminado) {
            if (dentro(mx,my, ANCHO/2-150, 348, 300, 54)) {
                if (pausa) alternarPausa(); else nuevaPartida();
            } else if (dentro(mx,my, ANCHO/2-150, 414, 300, 54)) {
                if (menu) audio.alternar(); else volverMenu();
            } else if (dentro(mx,my, ANCHO/2-150, 480, 300, 44)) {
                if (menu) System.exit(0); else audio.alternar();
            }
            return;
        }
        if (my < ALTO_BARRA && (mx < 760 || mx >= 1045)) {
            if (dentro(mx,my, PALA_X,0,PALA_W,110)) { tomarPala(); return; }
            if (dentro(mx,my, 1045,6,165,52)) { alternarPausa(); return; }
            for (int i = 0; i < POS_X.length; i++) {
                if (dentro(mx,my,POS_X[i],8,ANCHO_TARJETA,94)) { tomarPlanta(i+1); return; }
            }
            return;
        }

        if (!colocando && !pala.estaSeleccionada()) return; // Si no tengo planta ni pala seleccionada no hago nada

        int col = columnaDe(mundoX(mx));
        int fila = (int) Math.floor((mundoY(my) - ARRIBA) / (double) CELDA_ALTO);
        if (fila < 0 || fila >= FILAS || col < 0 || col >= COLUMNAS) return; // No puedo plantar fuera del jardin
        if (pala.estaSeleccionada()) {
            if (pala.quitarPlanta(tablero, fila, col)) { sonido("pala"); actualizarCursor(); }
            return;
        }
        if (tablero[fila][col] != null) return;

        Planta nueva;
        switch (seleccion) {
            case 2:  nueva = new Girasol(fila, col); break;
            case 3:  nueva = new Nuez(fila, col); break;
            case 4:  nueva = new Mina(fila, col); break;
            default: nueva = new Lanzaguisantes(fila, col);
        }

        if (soles >= nueva.getCosto() && recargaRestante[seleccion - 1] == 0) {
            soles -= nueva.getCosto();
            tablero[fila][col] = nueva;
            recargaRestante[seleccion - 1] = RECARGAS[seleccion - 1]; // Empieza el tiempo de espera de esa planta
            colocando = false; // Ya puse la planta, la quito del mouse
            sonidoAleatorio("plantar1", "plantar2");
        }
    }

    // Metodos que usan las plantas, zombies y demas objetos para consultar el juego.
    public Planta plantaEn(int fila, int col) {
        if (fila < 0 || fila >= FILAS || col < 0 || col >= COLUMNAS) return null;
        return tablero[fila][col];
    }

    // Busco el primer zombie vivo que esta delante de la planta en su misma fila.
    public Zombie primerZombieDelante(int fila, double x) {
        Zombie masCercano = null;
        for (Zombie z : zombies) {
            if (z.estaVivo() && z.getFila() == fila && z.getX() > x
                    && z.bordeIzquierdo() < FIN_PASTO+25
                    && (masCercano == null || z.getX() < masCercano.getX())) {
                masCercano = z;
            }
        }
        return masCercano;
    }

    // Reviso si la boca del zombie ya llego a la planta para que empiece a comersela.
    public Planta plantaEnContacto(int fila,double boca){
        if(fila<0||fila>=FILAS)return null;
        for(int c=COLUMNAS-1;c>=0;c--){Planta p=tablero[fila][c];if(p!=null&&p.estaVivo()&&boca>=p.getX()+9&&boca<=p.getX()+(p instanceof Lanzaguisantes?61:p instanceof Mina?57:56))return p;}
        return null;
    }

    // La papa se activa cuando un zombie de la misma fila pasa por encima de ella.
    // Reviso el ancho del zombie, no solo el punto donde empieza su imagen.
    public boolean zombiePisaMina(int fila, int col) {
        double centro = IZQ + (col + 0.5) * CELDA_ANCHO;
        for (Zombie z : zombies) {
            if (z.estaVivo() && z.getFila() == fila &&
                    z.bordeIzquierdo() <= centro + 12 && z.bordeDerecho() >= centro - 12) return true;
        }
        return false;
    }

    // Aqui hago una lista con todos los zombies que alcanza la explosion de la papa.
    // Divido las distancias entre las medidas de las casillas porque no son cuadradas.
    // Asi puedo usar el radio de 1.15 casillas aunque haya zombies en otra fila.
    public List<Zombie> zombiesEnRadio(int fila, int col, double radio) {
        List<Zombie> resultado = new ArrayList<>();
        double centroX = IZQ + (col + 0.5) * CELDA_ANCHO;
        for (Zombie z : zombies) {
            if (!z.estaVivo()) continue;
            double centroZombie = (z.bordeIzquierdo() + z.bordeDerecho()) / 2;
            double dx = (centroZombie - centroX) / CELDA_ANCHO;
            double dy = z.getFila() - fila;
            if (Math.hypot(dx, dy) <= radio) resultado.add(z);
        }
        return resultado;
    }

    // Busco los zombies vivos que estan pasando por esa casilla.
    public List<Zombie> zombiesEnCelda(int fila, int col) {
        List<Zombie> resultado = new ArrayList<>();
        for (Zombie z : zombies) {
            if (z.estaVivo() && z.getFila() == fila && columnaDe(z.getX()) == col) {
                resultado.add(z);
            }
        }
        return resultado;
    }

    // Busco si un guisante que va por esta fila ya toco a un zombie.
    public Zombie zombieQueToca(int fila, double x) {
        for (Zombie z : zombies) {
            if (z.estaVivo() && z.getFila() == fila
                    && x >= z.bordeIzquierdo() && x <= z.bordeDerecho()) {
                return z;
            }
        }
        return null;
    }

    public void agregarProyectil(Proyectil p) {
        nuevosProyectiles.add(p);
        sonidoAleatorio("disparo1", "disparo2");
    }

    // Si le di clic a un sol lo recojo y regreso true.
    private boolean recogerSol(int mx, int my) {
        if (terminado) return false;
        for (int i = listaSoles.size() - 1; i >= 0; i--) { // Empiezo por el ultimo que se dibujo
            Sol s = listaSoles.get(i);
            if (s.contiene(mx, my)) {
                s.recoger();
                soles += Sol.VALOR;
                sonido("sol");
                return true;
            }
        }
        return false;
    }

    public void agregarSol(Sol s) {
        listaSoles.add(s);
    }

    public Random getRandom() {
        return random;
    }

    public void agregarSoles(int cantidad) {
        soles += cantidad;
    }

    public void terminar() {
        if(!terminado) iniciarDerrota(zombies.stream().filter(Zombie::estaVivo).findFirst().orElse(null));
    }
    // Cuando ya no hay podadora y un zombie llega al limite empieza la derrota.
    private void iniciarDerrota(Zombie z){
        terminado=true; victoria=false; colocando=false; pala.cancelar(); avisoHorda=0;
        zombieDerrota=z; etapaDerrota=0; faseDerrota=0; derrotaFrames=0;
        actualizarCursor(); audio.musica(false);
    }
    // Aqui hago que el zombie vaya a la puerta, entre a la casa y despues salga el texto de derrota.
    private void actualizarDerrota(){
        faseDerrota++;
        if(etapaDerrota==0){
            camaraX=interpolar(CAMARA_JUEGO_X,0,faseDerrota/90.0);
            if(zombieDerrota!=null)zombieDerrota.caminarCinematica(124,344,0.85);
            if(faseDerrota>=90 && (zombieDerrota==null || zombieDerrota.cercaDe(124,344))){etapaDerrota=1;faseDerrota=0;}
        }else if(etapaDerrota==1){
            puertaAbierta=Math.min(1,faseDerrota/24f);
            if(faseDerrota>=30){etapaDerrota=2;faseDerrota=0;}
        }else if(etapaDerrota==2){
            if(zombieDerrota!=null){zombieDerrota.caminarCinematica(67,326,.46);zombieDerrota.opacidadCinematica(Math.max(0,1-Math.max(0,faseDerrota-104)/36f));}
            if(faseDerrota>=140){etapaDerrota=3;faseDerrota=0;sonido("scream");sonido("mordida1");}
        }else if(etapaDerrota==3){
            if(faseDerrota==28||faseDerrota==56)sonidoAleatorio("mordida1","mordida2","mordida3");
            if(faseDerrota>=85){etapaDerrota=4;faseDerrota=0;sonido("derrota");}
        }else{
            derrotaFrames++;
            if(derrotaFrames>=330)nuevaPartida();
        }
    }

    private int mundoX(int pantallaX) {
        return (int)Math.floor((pantallaX + camaraX) / ZOOM_X);
    }

    private int mundoY(int pantallaY) {
        return (int)Math.floor((pantallaY + CAMARA_JUEGO_Y) / ZOOM_Y);
    }

    private Graphics2D vistaMundo(Graphics2D g) {
        Graphics2D vista = (Graphics2D)g.create();
        vista.translate(-camaraX, -CAMARA_JUEGO_Y);
        vista.scale(ZOOM_X, ZOOM_Y);
        vista.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        return vista;
    }

    // Aqui preparo lo que se muestra antes de que empiece la partida de verdad.
    private void iniciarIntro() {
        enIntro = true;
        inicioIntro = System.nanoTime();
        camaraX = CAMARA_JUEGO_X;
        textoIntro = "";
        frameLetras = -1; sonidoLetrasIniciado = false; inicioLetras = 0;
        // Estos zombies solo salen para mostrar como empieza el nivel, no cuentan en las rondas.
        zombiesIntro.clear();
        for (int i = 0; i < posicionesIntro.length; i++) {
            int fila = (i * 3) % FILAS;
            zombiesIntro.add(i == 2 ? new ZombieCono(fila)
                    : i == 5 ? new ZombieBalde(fila) : new ZombieNormal(fila));
        }
        audio.musica("intro");
    }

    private double interpolar(double desde, double hasta, double t) {
        t = Math.max(0, Math.min(1, t));
        t = t * t * (3 - 2 * t);
        return desde + (hasta - desde) * t;
    }

    private void actualizarIntro() {
        for (Zombie z : zombiesIntro) z.animarVistaPrevia();
        double t = (System.nanoTime() - inicioIntro) / 1_000_000_000.0;
        if (t < 0.55) {
            camaraX = CAMARA_JUEGO_X;
        } else if (t < 1.95) {
            camaraX = interpolar(CAMARA_JUEGO_X, CAMARA_ZOMBIES_X, (t - 0.55) / 1.4);
        } else if (t < 3.10) {
            camaraX = CAMARA_ZOMBIES_X;
        } else if (t < 4.50) {
            camaraX = interpolar(CAMARA_ZOMBIES_X, CAMARA_JUEGO_X, (t - 3.10) / 1.4);
        } else {
            camaraX = CAMARA_JUEGO_X;
            zombiesIntro.clear();
            if (!sonidoLetrasIniciado) {
                sonidoLetrasIniciado = true;
                // Empiezo a contar cuando empieza el audio para que las letras salgan a tiempo.
                final long partida = inicioIntro;
                audio.iniciarLetras(instante -> {
                    if (enIntro && inicioIntro == partida) inicioLetras = instante;
                });
            }
            if (inicioLetras == 0) return;
            double letras = (System.nanoTime() - inicioLetras) / 1_000_000_000.0;
            if (letras < TIEMPO_SET) {
                frameLetras = Math.min(5, (int)(Math.max(0, letras) / TIEMPO_SET * 6));
                textoIntro = "READY...";
            } else if (letras < TIEMPO_PLANT) {
                frameLetras = 6 + Math.min(4, (int)((letras - TIEMPO_SET) / (TIEMPO_PLANT - TIEMPO_SET) * 5));
                textoIntro = "SET...";
            } else if (letras < FIN_LETRAS) {
                frameLetras = 11;
                textoIntro = "PLANT!";
            } else {
                textoIntro = "";
                frameLetras = -1;
                enIntro = false;
                audio.musica("musica");
            }
        }
    }

    private void dibujarZombiesIntro(Graphics2D g) {
        if (!enIntro) return;
        for (int i = 0; i < zombiesIntro.size(); i++) {
            Zombie z = zombiesIntro.get(i);
            Graphics2D copia = (Graphics2D)g.create();
            copia.translate(posicionesIntro[i] - z.getX(), 0);
            z.dibujar(copia);
            copia.dispose();
        }
    }

    private void dibujarTextoIntro(Graphics2D g) {
        if (textoIntro.isEmpty()) return;
        int indice = frameLetras < 6 ? 0 : frameLetras < 11 ? 1 : 2;
        Image sprite = spritesIntro[indice];
        if (sprite != null) {
            // Cambio el tamaño del texto conforme va apareciendo.
            double escala = indice == 0 ? 1 + 0.02 * frameLetras
                    : indice == 1 ? 1 + 0.02 * (frameLetras - 6) : 1.3;
            // Uso las medidas de la imagen original para que no se vea estirada.
            escala *= 1.15;
            int w = (int)Math.round(sprite.getWidth(null)*escala);
            int h = (int)Math.round(sprite.getHeight(null)*escala);
            Graphics2D imagen = (Graphics2D)g.create();
            imagen.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            imagen.drawImage(sprite, (ANCHO-w)/2, (ALTO-h)/2, w, h, null);
            imagen.dispose();
            return;
        }
        Graphics2D copia = (Graphics2D)g.create();
        copia.setFont(new Font("Serif", Font.BOLD, 92));
        java.awt.font.GlyphVector letras = copia.getFont().createGlyphVector(
                copia.getFontRenderContext(), textoIntro);
        java.awt.geom.Rectangle2D limites = letras.getVisualBounds();
        java.awt.Shape forma = letras.getOutline(
                (float)(ANCHO / 2.0 - limites.getCenterX()),
                (float)(ALTO / 2.0 - limites.getCenterY()));
        copia.setStroke(new java.awt.BasicStroke(8, java.awt.BasicStroke.CAP_ROUND,
                java.awt.BasicStroke.JOIN_ROUND));
        copia.setColor(new Color(38, 19, 12)); copia.draw(forma);
        copia.setColor(textoIntro.equals("PLANT!") ? new Color(165, 239, 57)
                : new Color(255, 212, 72));
        copia.fill(forma);
        copia.dispose();
    }

    // Aqui dibujo lo que se ve en la pantalla.
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (menu) { menuPrincipal.dibujar(g,mouseX,mouseY); g.dispose(); return; }

        Graphics2D mundo = vistaMundo(g);
        // Muevo el fondo junto con las plantas y los zombies para que no se descuadren.
        if (fondo != null) {
            mundo.drawImage(fondo, 0, 0, ANCHO, ALTO, null);
        } else {
            mundo.setColor(new Color(80, 140, 60));
            mundo.fillRect(0, 0, ANCHO, ALTO);
            for (int f = 0; f < FILAS; f++) {
                for (int c = 0; c < COLUMNAS; c++) {
                    mundo.setColor((f + c) % 2 == 0 ? new Color(110, 190, 70) : new Color(95, 175, 60));
                    mundo.fillRect(IZQ + c * CELDA_ANCHO, ARRIBA + f * CELDA_ALTO, CELDA_ANCHO, CELDA_ALTO);
                }
            }
        }
        // Dibujo primero los de arriba y despues los de abajo para que no se tapen al reves.
        if(terminado && !victoria && interiorCasa!=null && puertaAbierta>0){
            Graphics2D puerta=(Graphics2D)mundo.create();
            puerta.setComposite(java.awt.AlphaComposite.SrcOver.derive(puertaAbierta));
            puerta.drawImage(interiorCasa,82,289,94,178,null);puerta.dispose();
        }
        List<Zombie> orden = new ArrayList<>(zombies);
        orden.sort(java.util.Comparator.comparingDouble(Zombie::getY).thenComparingDouble(Zombie::getX));
        for(int f=0;f<FILAS;f++){
            podadoras[f].dibujar(mundo);
            for(Planta p:tablero[f])if(p!=null)p.dibujar(mundo);
            for(Zombie z:orden)if(z.getFila()==f && z!=zombieDerrota)z.dibujar(mundo);
        }
        if(zombieDerrota!=null && etapaDerrota<3){
            Graphics2D entrada=(Graphics2D)mundo.create();
            if(etapaDerrota==2)entrada.clipRect(82,0,ANCHO-82,ALTO);
            zombieDerrota.dibujar(entrada);entrada.dispose();
        }
        for (Proyectil p : proyectiles) p.dibujar(mundo);
        dibujarZombiesIntro(mundo);

        if (!enIntro && !terminado && !pausa) {
            if (colocando || pala.estaSeleccionada()) {
                int col = columnaDe(mundoX(mouseX));
                int fila = (int)Math.floor((mundoY(mouseY) - ARRIBA) / (double)CELDA_ALTO);
                if (fila >= 0 && fila < FILAS && col >= 0 && col < COLUMNAS) {
                    boolean ocupada = tablero[fila][col] != null;
                    if ((colocando && !ocupada) || (pala.estaSeleccionada() && ocupada)) {
                        mundo.setColor(pala.estaSeleccionada() ? new Color(255,60,60,90) : new Color(255,255,255,70));
                        mundo.fillRect(IZQ + col * CELDA_ANCHO, ARRIBA + fila * CELDA_ALTO, CELDA_ANCHO, CELDA_ALTO);
                    }
                }
            }
        }
        mundo.dispose();

        // La barra de soles y los botones se quedan fijos aunque se mueva la vista del jardin.
        if ((!enIntro || !textoIntro.isEmpty()) && (!terminado || victoria)) dibujarBarra(g);
        if (!enIntro && avisoHorda > 0 && !pausa && !terminado) dibujarAviso(g);
        Graphics2D solesVista = vistaMundo(g);
        for (Sol s : listaSoles) s.dibujar(solesVista);
        solesVista.dispose();
        if(!enIntro && (!terminado || victoria)) dibujarProgreso(g);
        if (!enIntro && !terminado && !pausa) {
            if (colocando) dibujarPlantaEnMouse(g);
            if (pala.estaSeleccionada() && mouseX >= 0 && mouseY >= ALTO_BARRA) pala.dibujar(g, mouseX - 14, mouseY - 52, 1.15);
        }
        if (enIntro) dibujarTextoIntro(g);
        if (pausa || terminado) dibujarPantalla(g);
        g.dispose();
    }

    private static boolean dentro(int mx, int my, int x, int y, int ancho, int alto) {
        return mx >= x && mx < x+ancho && my >= y && my < y+alto;
    }
    private void centrado(Graphics2D g, String texto, int x, int y) {
        g.drawString(texto, x - g.getFontMetrics().stringWidth(texto)/2, y);
    }
    private void boton(Graphics2D g, int x, int y, int w, int h, String texto) {
        g.setColor(dentro(mouseX,mouseY,x,y,w,h) ? new Color(118,151,59) : new Color(75,112,43));
        g.fillRoundRect(x,y,w,h,14,14);
        g.setColor(new Color(209,217,151)); g.drawRoundRect(x,y,w,h,14,14);
        g.setColor(Color.WHITE); g.setFont(new Font("SansSerif",Font.BOLD, h > 45 ? 20 : 15));
        centrado(g,texto,x+w/2,y+h/2+6);
    }
    private void dibujarBarra(Graphics2D g) {
        if (barraHUD != null) g.drawImage(barraHUD,0,0,760,109,null);
        else { g.setColor(new Color(121,62,28)); g.fillRoundRect(0,0,760,109,12,12); }
        g.setColor(new Color(39,27,16)); g.setFont(new Font("SansSerif",Font.BOLD,22)); centrado(g,String.valueOf(soles),53,98);
        for(int i=0;i<4;i++) {
            int x=POS_X[i], w=ANCHO_TARJETA; boolean falta=soles<COSTOS[i], recarga=recargaRestante[i]>0;
            g.setColor(new Color(53,33,24)); g.fillRoundRect(x-3,5,w+6,100,6,6);
            if(marcoSemilla!=null) g.drawImage(marcoSemilla,x,8,w,94,null);
            else { g.setColor(new Color(176,213,195)); g.fillRoundRect(x,8,w,94,6,6); }
            Image arte=arteTarjetas[i];
            if(arte!=null) { double k=Math.min(63.0/arte.getWidth(null),62.0/arte.getHeight(null)); int aw=(int)(arte.getWidth(null)*k), ah=(int)(arte.getHeight(null)*k); g.drawImage(arte,x+(w-aw)/2,14+(62-ah)/2,aw,ah,null); }
            if(falta||recarga) { g.setColor(new Color(13,20,25,145)); g.fillRoundRect(x,8,w,94,5,5); }
            if(recarga) { int h=(int)(67.0*recargaRestante[i]/RECARGAS[i]); g.setColor(new Color(0,0,0,125)); g.fillRect(x+3,10,w-6,h); g.setColor(new Color(240,215,115)); g.fillRect(x+3,10+h,w-6,2); }
            // Pongo el precio despues de oscurecer la tarjeta para que se siga viendo.
            g.setColor(new Color(29,29,22)); g.fillRect(x+4,81,w-8,17);
            g.setFont(new Font("SansSerif",Font.BOLD,19)); g.setColor(falta?new Color(255,66,54):Color.WHITE); centrado(g,String.valueOf(COSTOS[i]),x+w/2,98);
            if(colocando&&seleccion==i+1) { g.setColor(new Color(255,218,62)); g.drawRoundRect(x,8,w-1,93,5,5); }
        }
        if (pala.estaSeleccionada()) { g.setColor(new Color(255,215,65,160)); g.setStroke(new java.awt.BasicStroke(3)); g.drawRoundRect(PALA_X+3,3,PALA_W-6,98,12,12); }
        if(botonMenu!=null){g.drawImage(dentro(mouseX,mouseY,1045,6,165,52)?botonMenuHover:botonMenu,1045,6,165,52,null);}else boton(g,1045,6,165,52,"Menu");
    }
    // La barra se empieza a mostrar cuando sale el primer zombie. Avanza de derecha a izquierda.
    private void dibujarProgreso(Graphics2D g) {
        if(primerZombieVisible<0)return;
        int w=280,h=83,x=ANCHO-w-12,y=ALTO-88;
        int left=x+20,right=x+267,mid=(left+right)/2;
        double p;
        if(finalVisible>=0)p=1;
        else if(segundaVisible>=0)p=.5+.5*Math.min(.99,(ticks-segundaVisible)/(double)Math.max(1,Oleada.FINAL+180-segundaVisible));
        else p=.5*Math.min(.99,(ticks-primerZombieVisible)/(double)Math.max(1,Oleada.SEGUNDA+180-primerZombieVisible));
        int hx=right-(int)((right-left)*p);
        if(barraProgresoNueva!=null)g.drawImage(barraProgresoNueva,x,y,w,h,null);
        if(right>hx){g.setPaint(new java.awt.GradientPaint(0,y+40,new Color(195,246,102),0,y+52,new Color(66,154,21)));g.fillRect(hx,y+40,right-hx,12);}
        if(banderaNueva!=null){g.drawImage(banderaNueva,left-17,y+(finalVisible>=0?7:20),34,38,null);g.drawImage(banderaNueva,mid-17,y+(segundaVisible>=0?7:20),34,38,null);}
        if(cabezaProgreso!=null)g.drawImage(cabezaProgreso,hx-17,y+26,34,33,null);
    }
    private void dibujarAviso(Graphics2D g) {
        Image img=oleada.getNumero()==Oleada.TOTAL && avisoHorda<=200?finalWave:hugeWave;
        if(img!=null){int w=img==finalWave?330:Math.min(900,ANCHO-80),h=(int)(w*img.getHeight(null)/(double)img.getWidth(null));g.drawImage(img,(ANCHO-w)/2,(ALTO-h)/2,w,h,null);}
    }
    private void dibujarPantalla(Graphics2D g) {
        if(terminado && victoria){dibujarVictoria(g);return;}
        if(pausa && panelPausa!=null){dibujarPausa(g);return;}
        if(terminado && !victoria){
            if(etapaDerrota<4)return;
            g.setColor(new Color(0,0,0,Math.min(190,derrotaFrames*5)));g.fillRect(0,0,ANCHO,ALTO);
            if(gameOver!=null){double scale=Math.min(1,(derrotaFrames+1)/50.0);int w=(int)(480*scale),h=(int)(w*gameOver.getHeight(null)/(double)gameOver.getWidth(null));g.drawImage(gameOver,(ANCHO-w)/2,(ALTO-h)/2,w,h,null);}
            return;
        }
        g.setColor(new Color(0,0,0,145)); g.fillRect(0,0,ANCHO,ALTO);
        int centro=ANCHO/2;
        g.setColor(new Color(45,62,33,245)); g.fillRoundRect(centro-315,100,630,462,30,30);
        g.setColor(new Color(198,205,132)); g.drawRoundRect(centro-315,100,630,462,30,30);
        g.setColor(new Color(231,242,176)); g.setFont(new Font("SansSerif",Font.BOLD,44));
        centrado(g,menu?"PLANTAS VS ZOMBIES":pausa?"PARTIDA EN PAUSA":victoria?"¡VICTORIA!":"¡LOS ZOMBIES GANARON!",centro,166);
        g.setColor(Color.WHITE); g.setFont(new Font("SansSerif",Font.PLAIN,18));
        if(menu) {
            centrado(g,"Defiende el jardín en tres oleadas.",centro,212);
            centrado(g,"1–4 Plantas    5 Pala    P Pausa    M Audio",centro,254);
            centrado(g,"Clic para plantar o recoger soles. Esc cancela.",centro,284);
        } else {
            centrado(g,"Oleada "+oleada.getNumero()+" de "+Oleada.TOTAL+"  |  Eliminados: "+derrotados,centro,230);
            centrado(g,pausa?"El tiempo se ha detenido.":victoria?"Protegiste la casa de todas las oleadas.":"Puedes volver a intentarlo.",centro,270);
        }
        boton(g,centro-150,348,300,54,menu?"Jugar":pausa?"Continuar":"Jugar de nuevo");
        boton(g,centro-150,414,300,54,menu?(audio.estaHabilitado()?"Audio: activado":"Audio: desactivado"):"Menú principal");
        boton(g,centro-150,480,300,44,menu?"Salir":(audio.estaHabilitado()?"Silenciar audio":"Activar audio"));
    }

    // Aqui dibujo la nota y la flecha o la carta, depende de si ya recogimos la nota.
    private void dibujarVictoria(Graphics2D g){
        if(faseVictoria==0){
            int x=notaPantallaX(),y=notaPantallaY();
            if(notaDrop!=null)g.drawImage(notaDrop,x,y,NOTA_W,NOTA_H,null);
            int cx=x+NOTA_W/2, cy=y-29+(int)(5*Math.sin(framesVictoria*.11));
            int[] xs={cx-8,cx+8,cx+8,cx+19,cx,cx-19,cx-8};int[] ys={cy-17,cy-17,cy-3,cy-3,cy+12,cy-3,cy-3};
            g.setColor(new Color(255,215,64));g.fillPolygon(xs,ys,7);g.setColor(new Color(69,43,15));g.setStroke(new java.awt.BasicStroke(3));g.drawPolygon(xs,ys,7);return;
        }
        int osc=Math.min(170,framesVictoria*5);g.setColor(new Color(0,0,0,osc));g.fillRect(0,0,ANCHO,ALTO);
        if(faseVictoria<2)return;
        if(notaTitulo!=null)g.drawImage(notaTitulo,ANCHO/2-175,34,350,43,null);
        if(notaCarta!=null)g.drawImage(notaCarta,ANCHO/2-375,86,750,416,null);
        if(notaBoton!=null){g.drawImage(notaBoton,BOTON_V_X,BOTON_V_Y,BOTON_V_W,BOTON_V_H,null);if(dentro(mouseX,mouseY,BOTON_V_X,BOTON_V_Y,BOTON_V_W,BOTON_V_H)){g.setColor(new Color(255,230,120,45));g.fillRoundRect(BOTON_V_X,BOTON_V_Y,BOTON_V_W,BOTON_V_H,8,8);}}
    }

    private void dibujarPlantaEnMouse(Graphics2D g) {
        // Pongo la imagen de la planta en medio del mouse.
        Image icono = iconos[seleccion - 1];
        if (icono != null) {
            g.drawImage(icono, mouseX - icono.getWidth(null) / 2, mouseY - icono.getHeight(null) / 2, null);
        } else {
            // Si no se encuentra la imagen dibujo un circulo para saber donde estoy apuntando.
            g.setColor(new Color(255, 255, 255, 150));
            g.fillOval(mouseX - 25, mouseY - 25, 50, 50);
        }
    }
}