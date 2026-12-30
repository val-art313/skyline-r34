package cuerpovivo.nucleo;

/** El resultado: donde va y cuanto gira cada parte del modelo. Medidas en pixeles, con los pies en y = 24 y el frente en -z. */
public final class Pose {
    public static final int CABEZA = 0, TORSO = 1, BRAZO_D = 2, BRAZO_I = 3, PIERNA_D = 4, PIERNA_I = 5;
    public final float[][] lugar = new float[6][3];
    public final Giro[] giro = new Giro[6];
    /** Giro extra de lo que se lleva en cada mano, en grados. */
    public final float[] muneca = new float[2];
    /** Cuanto manda el mod sobre el juego: todo el cuerpo y cada brazo. */
    public float peso = 1;
    public final float[] brazo = {1, 1};
    /** Alto del torso: 1 = normal. Es lo unico que se deforma. */
    public float torso = 1;
    /** Partes que no se dibujan (primera persona). */
    public final boolean[] oculta = new boolean[6];

    public Pose() { for (int i = 0; i < 6; i++) giro[i] = new Giro(); }
    public Pose copiar(Pose o) {
        for (int i = 0; i < 6; i++) { System.arraycopy(o.lugar[i], 0, lugar[i], 0, 3); giro[i].poner(o.giro[i]); oculta[i] = o.oculta[i]; }
        muneca[0] = o.muneca[0]; muneca[1] = o.muneca[1]; brazo[0] = o.brazo[0]; brazo[1] = o.brazo[1]; peso = o.peso; torso = o.torso; return this;
    }
    /** Si se aplasta se ensancha un poco, y al reves. */
    public float ancho() { return 1 + (1 - torso) * .35F; }
    /** Un punto de una parte, ya en su lugar. */
    public void punto(int parte, float x, float y, float z, float[] o) {
        if (parte == TORSO) { y *= torso; x *= ancho(); z *= ancho(); }
        giro[parte].girar(x, y, z, o); o[0] += lugar[parte][0]; o[1] += lugar[parte][1]; o[2] += lugar[parte][2];
    }
}
