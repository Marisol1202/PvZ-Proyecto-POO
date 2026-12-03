package PvZ;
import java.awt.*;
// Aqui manejo las piezas que se le caen al zombie, como el brazo, la cabeza o la cubeta.
// Solo sirven para la animacion, no atacan ni cuentan como otro zombie.
public final class ParteZombie {
 private final Image img;private final double suelo,ancho,duracion;private double x,y,vx,vy,angulo,giro,tiempo;private boolean sueloTocado;
 ParteZombie(Image img,double x,double y,double suelo,double ancho,double vy,double vx,double duracion){this.img=img;this.x=x;this.y=y;this.suelo=suelo;this.ancho=ancho;this.vy=vy;this.vx=vx;this.duracion=duracion;giro=(vx<0?-1:1)*4;}
 void actualizar(double dt){tiempo+=dt;if(sueloTocado)return; x+=vx*dt;y+=vy*dt;vy+=370*dt;angulo+=giro*dt;if(y>=suelo-ancho*.35){y=suelo-ancho*.35;sueloTocado=true;}}
 void dibujar(Graphics2D original){if(img==null||tiempo>=duracion)return;Graphics2D g=(Graphics2D)original.create();g.translate(x,y);g.scale(1.24/1.62,1);g.rotate(angulo);g.setComposite(AlphaComposite.SrcOver.derive((float)Math.min(1,(duracion-tiempo)/.3)));int w=(int)ancho,h=(int)(w*img.getHeight(null)/(double)img.getWidth(null));g.drawImage(img,-w/2,-h/2,w,h,null);g.dispose();}
}
