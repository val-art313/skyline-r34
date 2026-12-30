package cuerpovivo.nucleo;

/** El resultado: donde va, cuanto gira y cuanto se dobla cada parte del modelo. Medidas en pixeles, con los pies en y = 24 y el frente en -z. */
public final class Pose {
    public static final int CABEZA = 0, TORSO = 1, BRAZO_D = 2, BRAZO_I = 3, PIERNA_D = 4, PIERNA_I = 5;
    /** A que altura estan el codo y la rodilla, contando desde el hombro y la cadera. */
    public static final float CODO = 4, RODILLA = 6;
    public final float[][] lugar = new float[6][3];
    public final Giro[] giro = new Giro[6];
    /** Cuanto se dobla la articulacion, en radianes: rodillas positivo, codos negativo. */
    public final float[] dobla = new float[6];
    /** Giro extra de lo que se lleva en cada mano, en grados. */
    public final float[] muneca = new float[2];
    /** Cuanto manda el mod sobre el juego: todo el cuerpo y cada brazo. */
    public float peso = 1;
    public final float[] brazo = {1, 1};
    /** Partes que no se dibujan (primera persona). */
    public final boolean[] oculta = new boolean[6];

    public Pose() { for (int i = 0; i < 6; i++) giro[i] = new Giro(); }
    public static float donde(int parte) { return parte < PIERNA_D ? CODO : RODILLA; }
    public Pose copiar(Pose o) {
        for (int i = 0; i < 6; i++) { System.arraycopy(o.lugar[i], 0, lugar[i], 0, 3); giro[i].poner(o.giro[i]); dobla[i] = o.dobla[i]; oculta[i] = o.oculta[i]; }
        muneca[0] = o.muneca[0]; muneca[1] = o.muneca[1]; brazo[0] = o.brazo[0]; brazo[1] = o.brazo[1]; peso = o.peso; return this;
    }

    /**
     * Quiebre marcado: las dos mitades quedan rectas y se cortan en diagonal justo en la articulacion.
     * Devuelve a que altura cae el corte para un punto que esta a z del eje.
     */
    public static float corte(float j, float a, float z) { return j - z * (float) Math.tan(Giro.limitar(a, -2.35F, 2.35F) / 2); }
    /** Lleva un punto de la mitad de abajo a su lugar. */
    public static void abajo(float y, float z, float j, float a, float[] o) { float c = Giro.cos(a), s = Giro.sin(a); y -= j; o[1] = j + y * c - z * s; o[2] = y * s + z * c; }

    /** Un punto de una parte, ya doblada y en su lugar. */
    public void punto(int parte, float x, float y, float z, float[] o) {
        float a = dobla[parte], j = donde(parte); o[0] = x; o[1] = y; o[2] = z;
        if (a != 0) { if (y > j + 1e-3F) abajo(y, z, j, a, o); else if (y > j - 1e-3F) o[1] = corte(j, a, z); }
        giro[parte].girar(o[0], o[1], o[2], o); o[0] += lugar[parte][0]; o[1] += lugar[parte][1]; o[2] += lugar[parte][2];
    }
}
