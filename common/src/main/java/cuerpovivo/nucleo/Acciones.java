package cuerpovivo.nucleo;

import static cuerpovivo.nucleo.Giro.*;

/**
 * Los gestos: cada uno es una lista de momentos clave y entre ellos se pasa por una curva suave.
 * Columnas: tiempo | brazo que actua: hombro, costado, abrir, muneca | pecho: inclinar, girar, ladear | cadera: bajar, avanzar.
 * Actua un solo brazo, siempre recto: el impulso lo dan la cintura y las piernas.
 * Los angulos del brazo son hacia adelante (-), hacia adentro (-), abrir (+). El pecho gira a la derecha con +.
 */
public final class Acciones {
    public static final int NADA = 0, DIRECTO = 1, CRUZADO = 2, GANCHO = 3, TAJO = 4, REVES = 5, HACHAZO = 6, BARRIDO = 7, ESTOCADA = 8, PONER = 9, USAR = 10, LANZAR = 11, SOLTAR = 12, CUANTAS = 13;
    /** Trabajos que se repiten mientras se rompe un bloque. */
    public static final int PICO = 1, HACHA = 2, PALA = 3, AZADA = 4, MANO = 5, FILO = 6;
    public static final int COLS = 10;

    private static final float[][][] G = new float[CUANTAS][][];
    /** Cuanto dura cada gesto y desde cuando empieza a soltarse, en ticks. */
    public static final float[] DURA = new float[CUANTAS], SUELTA = new float[CUANTAS];
    private static void g(int n, float dura, float suelta, float[]... k) { G[n] = k; DURA[n] = dura; SUELTA[n] = suelta; }
    static {
        //                          t     hom  cost abr mun   inc gir lad   baj  av
        g(DIRECTO, 9, 4.5F,
            new float[]{0,    -4,   4,  6,  0,   3, 14,  0,  .2F, .3F},
            new float[]{1.2F, 34,   8,  8,  0,   1, 30, -2,  .3F, 1.0F},
            new float[]{2.7F,-94, -10,  0,  0,  10,-32,  3,  .4F,-2.2F},
            new float[]{3.8F,-88, -12,  0,  0,   9,-27,  3,  .3F,-1.8F},
            new float[]{6.2F,-34,  -4,  3,  0,   4, -6,  1,  .1F,-.5F},
            new float[]{9,    -6,   0,  4,  0,   2,  0,  0,  0,   0});
        g(CRUZADO, 10, 5,
            new float[]{0,   -50,  40, 10,  0,   2, 20, -2,  .2F, .3F},
            new float[]{1.3F,-66,  78, 14,  0,   1, 40, -6,  .3F, .9F},
            new float[]{2.8F,-88,   2,  2,  0,   8,-12,  2,  .4F,-1.6F},
            new float[]{3.9F,-84, -46,  0,  0,  10,-40,  6,  .4F,-1.8F},
            new float[]{5.2F,-72, -56,  0,  0,   8,-42,  6,  .3F,-1.4F},
            new float[]{7.6F,-34, -24,  3,  0,   4,-16,  2,  .1F,-.5F},
            new float[]{10,   -6,   0,  4,  0,   2,  0,  0,  0,   0});
        g(GANCHO, 11, 6,
            new float[]{0,    10,   2,  8,  0,   8, 14,  3,  .4F, .3F},
            new float[]{1.6F, 48,   0, 10,  0,  15, 30,  8,  .8F, .9F},
            new float[]{3.2F,-70, -12,  2,  0,   2,-22, -4,  .1F,-1.6F},
            new float[]{4.6F,-146,-14,  2,  0,  -9,-36, -8, -.3F,-1.5F},
            new float[]{5.8F,-150,-14,  2,  0,  -9,-34, -7, -.3F,-1.2F},
            new float[]{8.2F,-66,  -6,  4,  0,   0,-10, -2,  0,  -.4F},
            new float[]{11,   -6,   0,  4,  0,   2,  0,  0,  0,   0});
        g(TAJO, 10, 5,
            new float[]{0,   -96,  30,  8,-10,   1, 22, -3,  .1F, .4F},
            new float[]{1.3F,-150, 40, 12,-26,  -3, 36, -8,  .1F, .9F},
            new float[]{2.5F,-96,   4,  4, 34,   7, -4,  2,  .4F,-1.3F},
            new float[]{3.6F,-52, -44,  0, 52,  12,-32,  8,  .6F,-2.0F},
            new float[]{5,   -36, -58,  0, 44,  10,-38,  8,  .5F,-1.7F},
            new float[]{7.5F,-30, -26,  3, 20,   5,-16,  3,  .2F,-.6F},
            new float[]{10,  -20,  -4,  4,  6,   2, -2,  0,  0,   0});
        g(REVES, 10, 5,
            new float[]{0,   -62, -54,  0, 14,   5,-24,  2,  .2F,-.3F},
            new float[]{1.3F,-88, -72,  0, -8,   2,-38, -4,  .2F, .3F},
            new float[]{2.6F,-90, -14,  4, 40,   6, -2,  0,  .4F,-1.5F},
            new float[]{3.7F,-86,  44,  8, 50,   3, 32, -5,  .4F,-1.5F},
            new float[]{5.1F,-74,  64, 10, 40,   1, 40, -6,  .3F,-.9F},
            new float[]{7.5F,-46,  30,  8, 18,   2, 16, -2,  .1F,-.2F},
            new float[]{10,  -20,   4,  4,  6,   2,  2,  0,  0,   0});
        g(HACHAZO, 12.5F, 7,
            new float[]{0,  -120,  10,  6,-10,  -2, 10,  0,  .1F, .5F},
            new float[]{2,  -188,  10,  8,-34, -12, 15, -3, -.2F,1.5F},
            new float[]{3.6F,-108, -8,  2, 30,  12, -6,  2,  .6F,-1.6F},
            new float[]{4.8F,-46, -16,  0, 50,  27,-16,  4, 1.1F,-2.4F},
            new float[]{6.4F,-36, -16,  0, 46,  25,-15,  4, 1.0F,-2.1F},
            new float[]{9.5F,-30,  -7,  4, 18,   9, -5,  1,  .4F,-.7F},
            new float[]{12.5F,-20,  0,  4,  6,   2,  0,  0,  0,   0});
        g(BARRIDO, 12, 6.5F,
            new float[]{0,   -78,  36, 10, 10,   3, 28, -3,  .3F, .4F},
            new float[]{1.9F,-88,  68, 16, 14,   4, 50, -8,  .5F, 1.0F},
            new float[]{3.4F,-86,   4,  6, 58,   9, -2,  0,  .7F,-1.6F},
            new float[]{4.7F,-78, -48,  2, 60,   9,-44,  7,  .7F,-2.0F},
            new float[]{6.4F,-68, -58,  2, 48,   7,-48,  7,  .6F,-1.6F},
            new float[]{9.2F,-40, -22,  4, 18,   4,-16,  2,  .2F,-.5F},
            new float[]{12,  -20,  -2,  4,  6,   2,  0,  0,  0,   0});
        g(ESTOCADA, 10, 5,
            new float[]{0,   -10,   4,  6, 50,   3, 18,  0,  .2F, .4F},
            new float[]{1.3F, 30,   6,  8, 78,   1, 34,  0,  .4F, 1.3F},
            new float[]{2.8F,-90,  -8,  1, 80,  11,-32,  2,  .8F,-3.0F},
            new float[]{4.2F,-86,  -8,  1, 78,  10,-28,  2,  .7F,-2.6F},
            new float[]{7,   -40,   0,  4, 34,   4, -6,  0,  .2F,-.6F},
            new float[]{10,  -20,   0,  4,  6,   2,  0,  0,  0,   0});
        g(PONER, 8, 3.6F,
            new float[]{0,   -40,   0,  4,  0,   2,  6,  0,  .1F, .1F},
            new float[]{.9F, -62,   8,  6, -8,   0, 13, -1,  .1F, .4F},
            new float[]{2.4F,-74, -14,  0, 20,  12,-15,  3,  .4F,-1.5F},
            new float[]{3.6F,-68, -14,  0, 18,  10,-13,  2,  .3F,-1.2F},
            new float[]{8,   -20,  -2,  4,  2,   2,  0,  0,  0,   0});
        g(USAR, 7, 3,
            new float[]{0,   -36,   0,  4,  0,   2,  4,  0,  0,   0},
            new float[]{2,   -78, -14,  0,  8,   5,-10,  1,  .1F,-.6F},
            new float[]{3.2F,-72, -14,  1,  8,   4, -8,  1,  .1F,-.5F},
            new float[]{7,   -16,   0,  4,  0,   2,  0,  0,  0,   0});
        g(LANZAR, 11, 5.5F,
            new float[]{0,  -120,  24, 10,-10,   0, 20, -2,  .1F, .5F},
            new float[]{1.6F,-196, 26, 14,-20,  -9, 38, -8,  .1F, 1.5F},
            new float[]{3.2F,-116,-10,  4, 16,  11,-22,  5,  .4F,-1.8F},
            new float[]{4.8F,-38, -40,  0, 16,  18,-40,  8,  .7F,-2.2F},
            new float[]{7.8F,-22, -18,  3,  6,   7,-14,  3,  .3F,-.8F},
            new float[]{11,  -12,   0,  4,  0,   2,  0,  0,  0,   0});
        g(SOLTAR, 8, 4,
            new float[]{0,   -20,   2,  4,  0,   2,  6,  0,  0,   .2F},
            new float[]{2.4F,-62,  -6,  6,  8,   5,-12,  1,  .1F,-.7F},
            new float[]{8,   -12,   0,  4,  0,   2,  0,  0,  0,   0});
    }

    // Trabajos: t va de 0 a 1 y vuelve a empezar. El golpe cae cerca de .5. Siempre con un solo brazo
    private static final float[][][] T = {null,
        { // pico
            {0,   -98,  -2,  4,  4,   2,  4,  0,  .2F, 0},
            {.26F,-164,  4,  6,-26,  -8, 15, -3, -.1F, 1.1F},
            {.36F,-162,  3,  6,-24,  -8, 14, -3, -.1F, 1.1F},
            {.50F,-80, -10,  1, 24,  14, -9,  3,  .6F,-1.1F},
            {.60F,-70, -11,  1, 26,  16,-10,  3,  .7F,-1.2F},
            {.80F,-80,  -6,  3, 16,   8, -3,  1,  .4F,-.4F}},
        { // hacha: de costado, girando la cintura
            {0,   -86,  16,  6, 20,   3, 14, -2,  .3F, .2F},
            {.28F,-96,  58, 14,  0,   0, 38, -8,  .3F, .9F},
            {.37F,-96,  56, 14,  0,   0, 37, -8,  .4F, .9F},
            {.50F,-84,  -6,  2, 48,   8,-16,  3,  .6F,-1.1F},
            {.60F,-80, -14,  2, 48,   9,-21,  4,  .6F,-1.2F},
            {.80F,-82,   0,  4, 34,   5, -4,  1,  .4F,-.4F}},
        { // pala: clava, hace palanca y tira la tierra
            {0,   -50,  -4,  5, 30,  12,  6,  0,  .4F, 0},
            {.24F,-16,   6,  8, 34,   9, 18, -2,  .3F, .9F},
            {.44F,-60, -12,  1, 50,  22,-12,  2,  .9F,-1.3F},
            {.56F,-56, -12,  1, 44,  22,-12,  2,  .9F,-1.1F},
            {.76F,-84, -26,  6, 12,   6,-20, -4,  .3F, .2F}},
        { // azada
            {0,   -88,  -4,  4, 10,   6,  2,  0,  .3F, 0},
            {.28F,-140,  2,  6,-10,  -3, 10, -2,  .1F, .7F},
            {.50F,-66, -12,  1, 40,  20, -8,  2,  .8F,-1.1F},
            {.66F,-46,  -8,  4, 34,  18,  0,  1,  .7F, .2F},
            {.84F,-68,  -6,  4, 20,  10,  2,  0,  .4F, .2F}},
        { // mano
            {0,   -50,   4,  5,  0,   5,  6,  0,  .2F, .1F},
            {.24F,-14,  12,  8,  0,   3, 20, -1,  .2F, .6F},
            {.46F,-90, -10,  0,  0,   9,-18,  2,  .4F,-1.3F},
            {.58F,-86, -10,  1,  0,   9,-17,  2,  .4F,-1.2F},
            {.80F,-66,  -2,  3,  0,   6, -4,  0,  .2F,-.3F}},
        { // filo: cortar con la espada u otra cosa, corto y rapido
            {0,   -86,   8,  6, 10,   2,  8, -1,  .1F, .1F},
            {.26F,-128, 26, 10,-14,  -2, 22, -4,  .1F, .6F},
            {.48F,-78, -20,  2, 36,   8,-15,  3,  .4F,-1.0F},
            {.60F,-68, -30,  2, 36,   8,-20,  4,  .4F,-.9F},
            {.80F,-76,  -8,  4, 22,   4, -4,  1,  .2F,-.3F}}};
    /** Ticks que dura cada vuelta. */
    public static final float[] VUELTA = {1, 10.5F, 10.5F, 12.5F, 11.5F, 9, 8.5F};

    /** Pasa por todos los momentos clave con una curva sin quiebres. */
    static void curva(float[][] k, float t, boolean gira, float[] o) {
        int n = k.length, i = 0;
        while (i < n - 1 && k[i + 1][0] <= t) i++;
        if (!gira && i >= n - 1) { System.arraycopy(k[n - 1], 0, o, 0, o.length); return; }
        float[] b = k[i], c = k[(i + 1) % n], a = i > 0 ? k[i - 1] : gira ? k[n - 1] : b, d = i + 2 < n ? k[i + 2] : gira ? k[(i + 2) % n] : c;
        float tb = b[0], tc = i + 1 < n ? c[0] : c[0] + 1, ta = i > 0 ? a[0] : gira ? a[0] - 1 : tb - 1, td = i + 2 < n ? d[0] : gira ? d[0] + 1 : tc + 1;
        float h = tc - tb, s = limitar((t - tb) / h, 0, 1), s2 = s * s, s3 = s2 * s;
        for (int j = 1; j < o.length; j++) {
            float m1 = pend(a[j], b[j], c[j], tb - ta, h), m2 = pend(b[j], c[j], d[j], h, td - tc);
            o[j] = (2 * s3 - 3 * s2 + 1) * b[j] + (s3 - 2 * s2 + s) * h * m1 + (-2 * s3 + 3 * s2) * c[j] + (s3 - s2) * h * m2;
        }
    }
    /** Pendiente que no se pasa de largo en los extremos: el brazo frena donde tiene que frenar. */
    private static float pend(float a, float b, float c, float h1, float h2) {
        float d1 = (b - a) / h1, d2 = (c - b) / h2; if (d1 * d2 <= 0) return 0;
        float w1 = 2 * h2 + h1, w2 = h2 + 2 * h1; return (w1 + w2) / (w1 / d1 + w2 / d2);
    }
    public static void gesto(int g, float t, float[] o) { curva(G[g], t, false, o); }
    public static void trabajo(int g, float t, float[] o) { curva(T[g], resto(t), true, o); }
    private Acciones() { }
}
