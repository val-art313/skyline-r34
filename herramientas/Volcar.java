import alas.core.*;import java.io.*;
/** Escribe los triangulos de una serie de posturas para mirarlas fuera del juego. */
public class Volcar{public static void main(String[] a)throws Exception{int niv=Integer.parseInt(a[1]);Malla m=Malla.de(niv);try(DataOutputStream o=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(a[0])))){
 for(int i=2;i<a.length;i++){Postura q;if(a[i].startsWith("v")){Aleteo l=new Aleteo();Aleteo.Datos d=new Aleteo.Datos();d.vuela=true;d.sube=.5f;d.vel=1.2f;float n=Float.parseFloat(a[i].substring(1));q=null;for(float t=0;t<=60+n;t+=.5f)q=l.cuadro(t,1,d);}else q=Postura.de(Float.parseFloat(a[i]),0);
 for(int s=1;s>=-1;s-=2){float[] p=m.mover(q,s);for(char c:m.caras){int b=c*6,v=c*Malla.V;o.writeFloat(p[b]+s*.05f);o.writeFloat(p[b+1]);o.writeFloat(p[b+2]);o.writeFloat(m.v[v+3]);o.writeFloat(m.v[v+4]);o.writeFloat(m.v[v+9]);}}}}}}
