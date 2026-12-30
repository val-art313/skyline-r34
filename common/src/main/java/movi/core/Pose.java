package movi.core;

/** Como queda cada parte del modelo: x, y, z (pixeles), giros (radianes) y cuanto se dobla. */
public final class Pose {
    public static final int CABEZA = 0, CUERPO = 1, BRAZO_D = 2, BRAZO_I = 3, PIERNA_D = 4, PIERNA_I = 5;
    public final float[][] p = new float[6][7];
    /** 1: manda esta pose; 0: manda la del juego (nadar, volar con elytra, dormir). */
    public float peso = 1;
    /** Cada brazo, 1: animacion del mod; 0: el giro lo pone el juego (arco, ballesta, catalejo...). */
    public float brazoD = 1, brazoI = 1;
    /** Cuanto inclina la muneca lo que lleva en cada mano (grados). */
    public float munD, munI;
    /** Cuanto se dobla cada parte cuando manda la pose del juego. */
    public final float[] sueltas = new float[6];
    public void copiar(Pose o) { for (int i = 0; i < 6; i++) { System.arraycopy(o.p[i], 0, p[i], 0, 7); sueltas[i] = o.sueltas[i]; } peso = o.peso; brazoD = o.brazoD; brazoI = o.brazoI; munD = o.munD; munI = o.munI; }
}
