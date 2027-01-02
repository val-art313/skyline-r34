package novia.core;

/** Como esta cada hueso, en radianes, y donde esta parada. Negativo en x: hacia adelante para brazos y piernas. */
public final class Pose {
    public static final int NORMAL = 0, CERRADOS = 1, FELIZ = 2, BESO = 3, HABLA = 4, TIERNA = 5;
    public final float[][] r = new float[Figura.CUANTOS][3]; /** En pixeles. */ public float x, y, z; public float giro, ladea, vuelca; public int cara; public boolean flor;
    public Pose pon(int h, float a, float b, float c) { r[h][0] = a; r[h][1] = b; r[h][2] = c; return this; }
    public Pose mas(int h, float a, float b, float c) { r[h][0] += a; r[h][1] += b; r[h][2] += c; return this; }
    /** Se acerca a la otra pose: 0 nada, 1 del todo. La cara y la flor cambian a la mitad. */
    public Pose hacia(Pose o, float k) {
        if (k <= 0) return this; for (int i = 0; i < r.length; i++) for (int j = 0; j < 3; j++) r[i][j] += (o.r[i][j] - r[i][j]) * k;
        x += (o.x - x) * k; y += (o.y - y) * k; z += (o.z - z) * k; giro += (o.giro - giro) * k; ladea += (o.ladea - ladea) * k; vuelca += (o.vuelca - vuelca) * k; if (k > .5F) { cara = o.cara; flor = o.flor; } return this;
    }
}
