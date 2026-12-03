package PvZ;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;
import java.util.Random;

// Aqui pongo lo que tienen en comun todos los zombies: caminar, comerse las plantas, recibir daño y morir.
// El cuerpo tiene 200 de vida y lo que sobra de vida es lo que aguanta el cono o la cubeta.
// En las clases de cada zombie uso super para mandar su vida, velocidad y daño.
// Las piezas que se caen son solo imagenes, no son otros zombies que haya que matar.
public abstract class Zombie extends Entidad {
    public static final int ANCHO=50;
    public static final double VELOCIDAD_NORMAL=Juego.CELDA_ANCHO/4.7/60.0;
    private static final double DT=1.0/60;
    private static final double X_CORRECCION=1.24/1.62;
    private static final Random AZAR=new Random();
    private static final double[][] PESOS={{0.13322,0.26655,0.29084,0.26095,0.28514,0.32589,0.35049,0.37342,0.37405,0.40612,0.45725,0.45564,0.45399,0.49447,0.55723,0.61528,0.68677,0.77427,0.81694,0.81392,0.87027,1.00841,1.07581,0.95463,0.79353,0.74063,0.71217,0.64073,0.57498,0.64569,0.73856,0.68655,0.66906,0.71758,0.71401,0.67849,0.63726,0.65626,0.70716,0.70279,0.61192,0.44714,0.41070,0.63701,1.01221,1.54861,2.04734,2.36148,2.68541,2.74800,1.96093,0.65947,0.03414,0.71086,1.91738,2.00317,1.27290,0.83874,0.48709,0.26237,0.40122,0.84674,1.72678,2.29481,1.82287,1.37386,1.35872,1.31257,1.32449,1.36347,1.31645,1.27692,1.25623,1.24640,1.33023,1.38892,1.32112,1.33895,1.43768,1.48352,1.62442,1.81178,1.84998,1.74237,1.52205,1.35660,1.35122,1.36754,1.01777,0.36043},{0.20159,0.23056,0.19326,0.23607,0.29250,0.29014,0.29112,0.33875,0.35467,0.38114,0.46619,0.53477,0.55546,0.52302,0.56381,0.63178,0.64727,0.73099,0.82247,0.87069,0.96555,1.05746,1.05945,0.91141,0.76863,0.75637,0.68463,0.61762,0.64669,0.69076,0.70127,0.63310,0.63591,0.71272,0.70507,0.66545,0.60570,0.57965,0.63801,0.67525,0.63363,0.48630,0.40166,0.59412,0.96025,1.45977,1.88536,1.96679,2.01642,2.20204,1.75680,0.62548,0.03691,0.59182,1.70988,2.05590,1.62216,1.21039,0.66874,0.24352,0.40582,0.98666,1.93560,2.49188,1.94637,1.43672,1.39871,1.20547,1.03402,1.26039,1.49627,1.40674,1.29466,1.32867,1.42187,1.53152,1.54513,1.41181,1.39584,1.48476,1.54517,1.70104,1.86621,1.82662,1.61861,1.46355,1.48013,1.53962,1.12451,0.42074}};
    private static final Image[] CONOS=imagenes("cone",3), CUBETAS=imagenes("bucket",3);
    private static final Image CABEZA=Recursos.cargar("Modern/head.png"), MANO=Recursos.cargar("Modern/hand.png");
    private static final Serie[][][] SERIES=new Serie[2][2][4];
    private static final String[] ESTADOS={"walk","eat","idle","die"};
    private static final int[][] CANTIDADES={{90,259,63,55},{90,121,63,65}};
    private static final int[][] ANCLAS_X={{83,77,69,83},{112,98,94,260}};
    private static final int[][] ANCLAS_Y={{197,203,196,155},{273,272,272,350}};
    private static Image[] imagenes(String prefijo,int n){Image[] r=new Image[n];for(int i=0;i<n;i++)r[i]=Recursos.cargar("Modern/"+prefijo+i+".png");return r;}
    private static final class Serie {
        final BufferedImage[] cuadros, blancos;
        final int[] cabezaX,cabezaY;
        Serie(String nombre,int n){cuadros=new BufferedImage[n];blancos=new BufferedImage[n];cabezaX=new int[n];cabezaY=new int[n];for(int i=0;i<n;i++){
            BufferedImage b=(BufferedImage)Recursos.cargar(String.format("Modern/%s_%03d.png",nombre,i));cuadros[i]=b;
            if(b==null)continue; int minX=b.getWidth(),maxX=0,minY=b.getHeight();
            for(int y=0;y<b.getHeight()*0.39;y++)for(int x=0;x<b.getWidth();x++){int p=b.getRGB(x,y);int r=(p>>16)&255,g=(p>>8)&255,bl=p&255;if((p>>>24)>120&&g>50&&g>=r*.94&&g>bl*1.08){minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);}}
            cabezaX[i]=maxX>minX?(minX+maxX)/2:b.getWidth()/3;cabezaY[i]=minY<b.getHeight()?minY:0;
        }}
        BufferedImage blanco(int i){if(blancos[i]==null&&cuadros[i]!=null){BufferedImage b=cuadros[i],r=new BufferedImage(b.getWidth(),b.getHeight(),BufferedImage.TYPE_INT_ARGB); Graphics2D g=r.createGraphics();g.drawImage(b,0,0,null);g.setComposite(AlphaComposite.SrcIn);g.setColor(Color.WHITE);g.fillRect(0,0,r.getWidth(),r.getHeight());g.dispose();blancos[i]=r;}return blancos[i];}
    }
    public static void precargar(){for(int b=0;b<2;b++)for(int herido=0;herido<2;herido++)for(int e=0;e<4;e++){if(herido==1&&e==3){SERIES[b][herido][e]=SERIES[b][0][e];continue;}SERIES[b][herido][e]=new Serie((b==1?"bandera":"normal")+"_"+ESTADOS[e]+(herido==1?"_hurt":""),CANTIDADES[b][e]);}}
    private static Serie serie(int b,int h,int e){if(SERIES[0][0][0]==null)precargar();return SERIES[b][h][e];}
    private final int fila,danio,vidaMaxima;
    private final double velocidad,ritmo;
    private double fasePaso, tiempoComer, tiempoIdle, tiempoMordida, flash, tiempoMuerte=-1;
    private boolean vistaPrevia,mordiendo,entradaSonada,sinBrazo,caidaSonada;
    private float opacidadCine=1;
    public void opacidadCinematica(float valor){opacidadCine=Math.max(0,Math.min(1,valor));}
    public boolean cercaDe(double x,double y){return Math.hypot(x-getX(),y-getY())<1;}
    // Este movimiento lo uso cuando pierde el jugador para llevar al zombie a la puerta.
    public void caminarCinematica(double x,double y,double velocidad){
        mordiendo=false;vistaPrevia=false;flash=0;double dx=x-getX(),dy=y-getY(),d=Math.hypot(dx,dy);
        if(d>0){double k=Math.min(1,velocidad/d);moverX(dx*k);moverY(dy*k);fasePaso=(fasePaso+.85)%90;}
    }
    private ParteZombie brazo,cabeza,cascoCaido;
    public Zombie(int fila,int vida,double velocidad,int danio){
        super(Juego.xAparicionZombie(),Juego.ARRIBA+fila*Juego.CELDA_ALTO,vida);this.fila=fila;this.vidaMaxima=vida;this.velocidad=velocidad;this.danio=danio;
        fasePaso=AZAR.nextDouble()*90;ritmo=.92+AZAR.nextDouble()*.16;tiempoIdle=AZAR.nextDouble()*2;
    }
    public int getFila(){return fila;}
    // Le resto los 200 de vida del cuerpo para saber cuanto le queda de cono o cubeta.
    public int vidaProteccion(){return Math.max(0,getVida()-200);}
    // Uso la vida de la proteccion para saber si dibujo la cubeta o el cono entero, roto o ya sin proteccion.
    public int etapaProteccion(){int total=vidaMaxima-200, resto=vidaProteccion();if(total<=0||resto==0)return -1;return resto*3>total*2?0:resto*3>total?1:2;}
    public boolean sinBrazo(){return sinBrazo;}
    // No lo quito en cuanto llega a 0, primero dejo que termine su animacion de muerte.
    public boolean debeEliminarse(){return !estaVivo()&&tiempoMuerte>=3.2;}
    public boolean estaMordiendo(){return mordiendo&&estaVivo();}
    public double bocaX(){return getX()+5;}
    public double bordeIzquierdo(){return getX()-6;}
    public double bordeDerecho(){return getX()+48;}
    private int tipo(){return this instanceof ZombieBandera?3:this instanceof ZombieCono?1:this instanceof ZombieBalde?2:0;}
    private double baseY(){return getY()+82;}
    @Override public void recibirDanio(int dano){
        if(!estaVivo()||dano<=0)return;int anterior=vidaProteccion();super.recibirDanio(dano);flash=.13;
        if(anterior>0&&vidaProteccion()==0){Image i=tipo()==1?CONOS[2]:tipo()==2?CUBETAS[2]:null;if(i!=null)cascoCaido=new ParteZombie(i,getX()+17,baseY()-110,baseY(),38,-28,-100,1.2);}
        if(!sinBrazo&&getVida()<=100){sinBrazo=true;brazo=new ParteZombie(MANO,getX()+8,baseY()-46,baseY(),21,-35,-85,1.3);}
        if(!estaVivo()){mordiendo=false;tiempoMuerte=0;cabeza=new ParteZombie(CABEZA,getX()+10,baseY()-116,baseY(),42,-45-AZAR.nextDouble()*30,-65+AZAR.nextDouble()*130,2.4);}
    }
    public void animarVistaPrevia(){vistaPrevia=true;tiempoIdle+=DT*ritmo;}
    public void sonidoEntrada(Juego juego){if(entradaSonada||!estaVivo()||getX()>Juego.FIN_PASTO+30)return;entradaSonada=true;juego.sonidoAleatorio("zombie1","zombie2","zombie3","zombie4","zombie5","zombie6");}
    @Override public void actualizar(Juego juego){
        flash=Math.max(0,flash-DT);if(brazo!=null)brazo.actualizar(DT);if(cabeza!=null)cabeza.actualizar(DT);if(cascoCaido!=null)cascoCaido.actualizar(DT);
        if(!estaVivo()){tiempoMuerte+=DT;if(!caidaSonada){caidaSonada=true;juego.sonidoAleatorio("caida1","caida2");}return;}
        Planta planta=juego.plantaEnContacto(fila,bocaX());boolean antes=mordiendo;mordiendo=planta!=null&&planta.estaVivo();
        if(mordiendo){if(!antes){tiempoComer=0;tiempoMordida=0;} tiempoComer+=DT;tiempoMordida+=DT;
            if(tiempoMordida>=.5){tiempoMordida-=.5;planta.recibirDanio(danio/2);juego.sonidoAleatorio("mordida1","mordida2","mordida3");if(!planta.estaVivo())juego.sonido("tragar");}
        }else{tiempoMordida=0;double paso=30*DT*ritmo;int tipoPaso=tipo()==3?1:0;int i=(int)fasePaso;double f=fasePaso-i;double peso=PESOS[tipoPaso][i]*(1-f)+PESOS[tipoPaso][(i+1)%90]*f;moverX(-velocidad*peso);fasePaso=(fasePaso+paso)%90;}
        juego.comprobarPodadora(this);
    }
    // Dibujo el zombie segun lo que este haciendo y la proteccion que todavia tenga.
    protected void dibujarZombie(Graphics2D original,int casco){
        int b=casco==3?1:0, e=!estaVivo()?3:vistaPrevia?2:mordiendo?1:0;Serie s=serie(b,sinBrazo?1:0,e);
        int idx=e==3?Math.min(s.cuadros.length-1,(int)(tiempoMuerte*30)):e==2?(int)(tiempoIdle*30)%s.cuadros.length:e==1?(int)(tiempoComer*30)%s.cuadros.length:(int)fasePaso;
        BufferedImage f=s.cuadros[idx]; if(f==null)return;
        Graphics2D g=(Graphics2D)original.create();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.translate(getX()+25,baseY());g.scale(X_CORRECCION,1);
        double alpha=e==3?Math.max(0,Math.min(1,(3.2-tiempoMuerte)/.65)):1;g.setComposite(AlphaComposite.SrcOver.derive((float)alpha*opacidadCine));
        double k=b==1?.58:.61; int ax=ANCLAS_X[b][e],ay=ANCLAS_Y[b][e];
        if(e!=3){g.setColor(new Color(0,0,0,65));g.fillOval(-25,-5,50,9);}
        AffineTransform t=new AffineTransform();t.translate(-ax*k,-ay*k);t.scale(k,k);g.drawImage(f,t,null);
        int etapa=etapaProteccion();if(e!=3&&etapa>=0&&(casco==1||casco==2)){
            Image img=(casco==1?CONOS:CUBETAS)[etapa];if(img!=null){int w=casco==1?50:43,h=(int)(w*img.getHeight(null)/(double)img.getWidth(null));int x=(int)((s.cabezaX[idx]-ax)*k-w/2),y=(int)((s.cabezaY[idx]-ay)*k-h*(casco==2?.37:.68));g.drawImage(img,x,y,w,h,null);}
        }
        if(flash>0&&e!=3){g.setComposite(AlphaComposite.SrcOver.derive((float)(.60*flash/.13)));g.drawImage(s.blanco(idx),t,null);}
        g.dispose();if(brazo!=null)brazo.dibujar(original);if(cabeza!=null)cabeza.dibujar(original);if(cascoCaido!=null)cascoCaido.dibujar(original);
    }
}
