package r34.core;

/** Todo lo que hace falta para dibujar el auto en un cuadro. Se llena en la extraccion y despues no cambia. */
public final class CarFrame {
    public float yaw, pitch, roll, steer, wipe;
    public final float[] spin = new float[4], susp = new float[4];
    /** camara menos posicion del auto, en ejes del mundo. */ public float cx, cy = 1, cz = 6;
    /** luz empaquetada de Minecraft. */ public int light = FULL;
    public boolean low, high, brake, reverse, inside; public float turnL, turnR;
    /** 0..1 */ public float rain, wet; public float time;
    /** Suciedad 0..1: nieve de las ruedas, nieve caida encima, arena, cuanto es arena roja. */ public float snow, cover, sand, red;
    /** 0 = pleno dia, 1 = noche cerrada: solo afecta resplandores. */ public float dark;
    /** Apero del tractor: 0 plegado y levantado, 1 abierto y trabajando. */ public float tool;
    /** Nivel de detalle ya elegido (con margen, para que no vaya y venga en el limite); -1: segun la distancia. */ public int lod = -1;
    /** Piso debajo del auto y posicion en el mundo de este cuadro, para la sombra. */ public GroundShadow ground; public double px, py, pz;
    public static final int FULL = 0xF000F0;
}
