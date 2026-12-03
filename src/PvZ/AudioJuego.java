package PvZ;

import javax.sound.sampled.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.HashMap;
import java.util.Map;

// Aqui manejo la musica y los sonidos, los cargo y reproduzco aparte para que no se trabe el juego.
// Puedo cambiar el volumen de la musica y los efectos por separado. Si falla el audio el juego sigue.
public class AudioJuego {
    private static final ExecutorService HILO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "audio-pvz"); t.setDaemon(true); return t;
    });
    private final Map<String, Clip> clips = new HashMap<>();
    private final Map<String, java.util.List<Clip>> extras = new HashMap<>();
    public void efectoAleatorio(String... nombres) {
        if(nombres.length>0) efecto(nombres[java.util.concurrent.ThreadLocalRandom.current().nextInt(nombres.length)]);
    }
    private volatile boolean habilitado = true;
    private volatile boolean musicaActiva;
    private volatile String pista = "musica";
    private volatile int volumenMusica=75, volumenEfectos=85;
    public AudioJuego() { HILO.execute(()-> { clip("pausa"); clip("aventura"); if (AudioJuego.class.getResource("/Audio/readysetplant.wav") != null) clip("readysetplant"); }); }
    // Cuando empieza la aventura paro la musica del menu y aviso cuando empieza el sonido.
    public void iniciarAventura(java.util.function.LongConsumer alComenzar) {
        musicaActiva = false;
        HILO.execute(() -> {
            long instante = System.nanoTime();
            try {
                sincronizar();
                if (habilitado) {
                    Clip c = clip("aventura");
                    if (c != null) {
                        c.stop();
                        c.setFramePosition(0);
                        instante = System.nanoTime();
                        c.start();
                    } else instante = System.nanoTime();
                } else instante = System.nanoTime();
            } catch (RuntimeException ex) {
                instante = System.nanoTime();
            } finally {
                final long inicio = instante;
                javax.swing.SwingUtilities.invokeLater(() -> alComenzar.accept(inicio));
            }
        });
    }
    // Aqui suena el efecto de las letras del inicio sin parar la musica.
    public void iniciarLetras(java.util.function.LongConsumer alComenzar) {
        HILO.execute(() -> {
            long instante = System.nanoTime();
            try {
                if (habilitado) {
                    Clip c = clip("readysetplant");
                    if (c != null) {
                        c.stop();
                        c.setFramePosition(0);
                        instante = System.nanoTime();
                        c.start();
                    } else instante = System.nanoTime();
                } else instante = System.nanoTime();
            } catch (RuntimeException ex) {
                instante = System.nanoTime();
            } finally {
                final long inicio = instante;
                javax.swing.SwingUtilities.invokeLater(() -> alComenzar.accept(inicio));
            }
        });
    }
    public int getVolumenMusica(){return volumenMusica;}
    public int getVolumenEfectos(){return volumenEfectos;}
    public void setVolumenMusica(int v){volumenMusica=v; HILO.execute(this::ajustarVolumenes);}
    public void setVolumenEfectos(int v){volumenEfectos=v; HILO.execute(this::ajustarVolumenes);}
    private void ajustarVolumenes(){clips.forEach(this::ajustarVolumen); extras.forEach((n,lista)->lista.forEach(c->ajustarVolumen(n,c)));}
    private void ajustarVolumen(String nombre, Clip c){
        int v=esMusica(nombre)?volumenMusica:volumenEfectos;
        if(c.isControlSupported(FloatControl.Type.MASTER_GAIN)){
            FloatControl gain=(FloatControl)c.getControl(FloatControl.Type.MASTER_GAIN);
            float db=v==0?gain.getMinimum():(float)(20*Math.log10(v/100.0));
            gain.setValue(Math.max(gain.getMinimum(),Math.min(gain.getMaximum(),db)));
        }
        if(c.isControlSupported(BooleanControl.Type.MUTE)) ((BooleanControl)c.getControl(BooleanControl.Type.MUTE)).setValue(v==0);
    }
    private boolean esMusica(String nombre) {
        return nombre.equals("menu") || nombre.equals("intro") || nombre.equals("musica");
    }
    public boolean estaHabilitado() { return habilitado; }
    private Clip clip(String nombre) {
        if (clips.containsKey(nombre)) return clips.get(nombre);
        Clip c = abrir(nombre); if (c != null) clips.put(nombre,c); return c;
    }
    private Clip abrir(String nombre) {
        java.net.URL recurso = AudioJuego.class.getResource("/Audio/" + nombre + ".wav");
        if (recurso == null) {
            System.err.println("No se encontró /Audio/" + nombre + ".wav");
            return null;
        }
        Clip c = null;
        try (AudioInputStream in = AudioSystem.getAudioInputStream(
                recurso)) {
            c = AudioSystem.getClip(); c.open(in); ajustarVolumen(nombre,c); return c;
        } catch (Exception e) { if (c != null) c.close(); System.err.println("Audio no disponible: " + nombre + " (" + e.getMessage() + ")"); return null; }
    }
    public void efecto(String nombre) {
        if (!habilitado) return;
        HILO.execute(() -> {
            if (!habilitado) return;
            Clip c = clip(nombre);
            if (c == null) return;
            if(c.isRunning()) {
                java.util.List<Clip> lista=extras.computeIfAbsent(nombre,k->new java.util.ArrayList<>());
                c=lista.stream().filter(a->!a.isRunning()).findFirst().orElse(null);
                if(c==null && lista.size()<2) { c=abrir(nombre); if(c!=null) lista.add(c); }
            }
            if(c!=null) { c.setFramePosition(0); c.start(); }
        });
    }
    public void musica(boolean activa) { musicaActiva = activa; HILO.execute(this::sincronizar); }
    public void musica(String nombre) {
        pista = nombre;
        musica(true);
    }
    public void alternar() { habilitado = !habilitado; HILO.execute(this::sincronizar); }
    private void desvanecer(Clip c,int duracion) {
        if(!c.isRunning()) return;
        if(!c.isControlSupported(FloatControl.Type.MASTER_GAIN)) { c.stop(); return; }
        FloatControl gain=(FloatControl)c.getControl(FloatControl.Type.MASTER_GAIN);
        float inicio=gain.getValue();
        try { for(int i=1;i<=20;i++) {
            double factor=Math.max(.001,1-i/20.0);
            gain.setValue(Math.max(gain.getMinimum(),Math.min(gain.getMaximum(),inicio+(float)(20*Math.log10(factor)))));
            Thread.sleep(duracion/20);
        }} catch(InterruptedException ex){Thread.currentThread().interrupt();} finally {c.stop(); c.setFramePosition(0); gain.setValue(inicio);}
    }
    private void sincronizar() {
        if (!habilitado) {
            for (Clip c : clips.values()) c.stop();
            extras.values().forEach(lista->lista.forEach(Clip::stop));
            return;
        }
        String destino = musicaActiva ? pista : null;
        // Paro la musica anterior antes de poner otra.
        for (String nombre : new String[]{"menu", "intro", "musica"}) {
            Clip anterior = clips.get(nombre);
            if (anterior != null && !nombre.equals(destino)) {
                if (nombre.equals("intro") && "musica".equals(destino)) desvanecer(anterior,400); else anterior.stop();
                if (destino != null || !nombre.equals(pista)) anterior.setFramePosition(0);
            }
        }
        if (destino == null) {
            clips.forEach((n,c)->{if(!esMusica(n)) c.stop();});
            extras.values().forEach(lista->lista.forEach(Clip::stop));
            return;
        }
        if ("menu".equals(destino) || "intro".equals(destino)) {
            clips.forEach((n,c)->{if(!esMusica(n)) c.stop();});
            extras.values().forEach(lista->lista.forEach(Clip::stop));
        }
        Clip letras = clips.get("readysetplant");
        if (!"musica".equals(destino) && letras != null && letras.isRunning()) letras.stop();
        Clip aventura = clips.get("aventura");
        if (aventura != null && aventura.isRunning()) aventura.stop();
        // Cada pantalla tiene su propia musica, no pongo otra si no se encuentra el archivo.
        Clip c = clip(destino);
        if (c != null && !c.isRunning()) c.loop(Clip.LOOP_CONTINUOUSLY);
    }
}
