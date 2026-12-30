package cuerpovivo.nucleo;

import static cuerpovivo.nucleo.Giro.*;

/**
 * Los gestos: cada uno es una lista de momentos clave y entre ellos se pasa por una curva suave.
 * Columnas: tiempo | brazo que actua: hombro, costado, abrir, codo, giro, muneca | pecho: inclinar, girar, ladear | cadera: bajar, avanzar.
 * Actua un solo brazo: el impulso lo dan la cintura y las piernas.
 * Los angulos del brazo son hacia adelante (-), hacia adentro (-), abrir (+). El pecho gira a la derecha con +.
 */
public final class Acciones {
    public static final int NADA = 0, DIRECTO = 1, CRUZADO = 2, GANCHO = 3, TAJO = 4, REVES = 5, HACHAZO = 6, BARRIDO = 7, ESTOCADA = 8, PONER = 9, USAR = 10, LANZAR = 11, SOLTAR = 12, CUANTAS = 13;
    /** Trabajos que se repiten mientras se rompe un bloque. */
    public static final int PICO = 1, HACHA = 2, PALA = 3, AZADA = 4, MANO = 5, FILO = 6;
    public static final int COLS = 12;

    private static final float[][][] G = new float[CUANTAS][][];
    /** Cuanto dura cada gesto y desde cuando empieza a soltarse, en ticks. */
    public static final float[] DURA = new float[CUANTAS], SUELTA = new float[CUANTAS];
    private static void g(int n, float dura, float suelta, float[]... k) { G[n] = k; DURA[n] = dura; SUELTA[n] = suelta; }
    static {
        //  tiempo | hombro costado abrir codo giro muneca | inclinar girar ladear | bajar avanzar
        g(DIRECTO, 9F, 4.5F,
            new float[]{0, -35, 10, 6, 100, -20, 0, 4, 16, 0, 0.5F, 0.4F},
            new float[]{1.1F, -24, 14, 8, 118, -22, 0, 3, 28, 0, 0.8F, 0.9F},
            new float[]{2.6F, -92, -12, 2, 3, -40, 0, 9, -32, 2, 1, -2},
            new float[]{3.7F, -86, -12, 3, 14, -36, 0, 8, -26, 2, 0.9F, -1.6F},
            new float[]{6, -48, -4, 5, 66, -20, 0, 5, -6, 0, 0.5F, -0.4F},
            new float[]{9, -14, 0, 4, 22, -8, 0, 2, 0, 0, 0.1F, 0});
        g(CRUZADO, 10F, 5F,
            new float[]{0, -56, 30, 10, 70, -10, 0, 3, 20, -2, 0.5F, 0.4F},
            new float[]{1.3F, -72, 66, 14, 78, -6, 0, 2, 42, -6, 0.8F, 1},
            new float[]{2.8F, -88, 4, 4, 42, -10, 0, 9, -12, 2, 1.2F, -1.8F},
            new float[]{3.9F, -84, -40, 2, 46, -10, 0, 10, -42, 6, 1.2F, -1.8F},
            new float[]{5.2F, -70, -46, 2, 58, -10, 0, 8, -42, 6, 1, -1.4F},
            new float[]{7.6F, -34, -18, 4, 46, -8, 0, 4, -16, 2, 0.4F, -0.5F},
            new float[]{10, -10, 0, 4, 20, -8, 0, 2, 0, 0, 0.1F, 0});
        g(GANCHO, 11F, 6F,
            new float[]{0, -14, 6, 8, 80, -10, 0, 8, 18, 4, 1, 0.4F},
            new float[]{1.6F, 16, 6, 12, 76, -10, 0, 16, 36, 9, 2.4F, 1},
            new float[]{3.3F, -90, -22, 4, 74, -18, 0, -3, -32, -7, -0.2F, -1.6F},
            new float[]{4.7F, -128, -26, 4, 66, -18, 0, -9, -40, -9, -0.4F, -1.4F},
            new float[]{7.6F, -62, -10, 5, 70, -16, 0, 2, -10, -2, 0.3F, -0.4F},
            new float[]{11, -10, 0, 4, 20, -8, 0, 2, 0, 0, 0.1F, 0});
        g(TAJO, 10F, 5F,
            new float[]{0, -78, 30, 8, 70, 0, 10, 2, 22, -3, 0.3F, 0.4F},
            new float[]{1.3F, -128, 46, 12, 68, 0, -10, 0, 38, -8, 0.4F, 0.9F},
            new float[]{2.5F, -88, 6, 4, 18, 0, 46, 8, -4, 2, 0.9F, -1.2F},
            new float[]{3.6F, -50, -46, 0, 12, 0, 58, 13, -34, 8, 1.3F, -2},
            new float[]{5, -34, -60, 0, 28, 0, 48, 11, -40, 8, 1.1F, -1.7F},
            new float[]{7.5F, -30, -28, 3, 42, 0, 24, 5, -18, 3, 0.5F, -0.6F},
            new float[]{10, -18, -4, 4, 28, 0, 6, 2, -2, 0, 0.1F, 0});
        g(REVES, 10F, 5F,
            new float[]{0, -52, -52, 0, 58, 0, 30, 6, -26, 2, 0.5F, -0.4F},
            new float[]{1.3F, -78, -70, 0, 78, 0, 14, 3, -40, -4, 0.5F, 0.3F},
            new float[]{2.6F, -88, -14, 4, 16, 0, 54, 7, -2, 0, 0.8F, -1.4F},
            new float[]{3.7F, -86, 46, 8, 8, 0, 56, 4, 34, -5, 0.8F, -1.4F},
            new float[]{5.1F, -74, 64, 10, 22, 0, 46, 2, 42, -6, 0.6F, -0.9F},
            new float[]{7.5F, -46, 30, 8, 42, 0, 20, 2, 18, -2, 0.3F, -0.2F},
            new float[]{10, -18, 4, 4, 28, 0, 6, 2, 2, 0, 0.1F, 0});
        g(HACHAZO, 12.5F, 7F,
            new float[]{0, -110, 10, 6, 80, 0, 0, -2, 10, 0, 0.2F, 0.6F},
            new float[]{2, -172, 12, 8, 66, 0, -28, -13, 16, -3, -0.3F, 1.6F},
            new float[]{3.6F, -104, -8, 2, 14, 0, 36, 12, -6, 2, 1.4F, -1.6F},
            new float[]{4.8F, -44, -16, 0, 6, 0, 54, 27, -16, 4, 2.6F, -2.4F},
            new float[]{6.4F, -34, -16, 0, 16, 0, 50, 25, -15, 4, 2.4F, -2.1F},
            new float[]{9.5F, -30, -7, 4, 36, 0, 20, 9, -5, 1, 0.9F, -0.7F},
            new float[]{12.5F, -18, 0, 4, 28, 0, 6, 2, 0, 0, 0.1F, 0});
        g(BARRIDO, 12F, 6.5F,
            new float[]{0, -70, 36, 10, 66, 0, 18, 4, 30, -3, 0.6F, 0.4F},
            new float[]{1.9F, -84, 66, 16, 48, 0, 22, 6, 52, -8, 1.2F, 1},
            new float[]{3.4F, -84, 4, 6, 10, 0, 62, 10, -2, 0, 1.7F, -1.6F},
            new float[]{4.7F, -76, -48, 2, 10, 0, 62, 10, -46, 7, 1.7F, -2},
            new float[]{6.4F, -66, -60, 2, 26, 0, 50, 8, -50, 7, 1.4F, -1.6F},
            new float[]{9.2F, -40, -24, 4, 42, 0, 20, 4, -18, 2, 0.6F, -0.5F},
            new float[]{12, -18, -2, 4, 28, 0, 6, 2, 0, 0, 0.1F, 0});
        g(ESTOCADA, 10F, 5F,
            new float[]{0, -42, 10, 6, 90, -10, 40, 3, 20, 0, 0.5F, 0.5F},
            new float[]{1.3F, -22, 12, 8, 106, -12, 54, 2, 38, 0, 0.9F, 1.4F},
            new float[]{2.8F, -90, -8, 2, 5, 0, 80, 12, -32, 2, 2, -3.2F},
            new float[]{4.2F, -86, -8, 2, 10, 0, 78, 11, -28, 2, 1.8F, -2.8F},
            new float[]{7, -42, 0, 5, 56, 0, 34, 4, -4, 0, 0.6F, -0.6F},
            new float[]{10, -18, 0, 4, 28, 0, 6, 2, 0, 0, 0.1F, 0});
        g(PONER, 8F, 3.6F,
            new float[]{0, -40, 0, 4, 60, 0, 0, 3, 6, 0, 0.2F, 0.1F},
            new float[]{0.9F, -50, 4, 6, 80, 0, -6, 1, 14, -1, 0.1F, 0.5F},
            new float[]{2.4F, -76, -14, 1, 10, 0, 20, 13, -15, 3, 1.1F, -1.5F},
            new float[]{3.6F, -70, -14, 1, 18, 0, 18, 11, -13, 2, 0.9F, -1.2F},
            new float[]{8, -18, -2, 4, 26, 0, 2, 2, 0, 0, 0.1F, 0});
        g(USAR, 7F, 3F,
            new float[]{0, -40, 0, 4, 54, 0, 0, 2, 4, 0, 0, 0},
            new float[]{2, -78, -14, 0, 14, 0, 8, 6, -10, 1, 0.4F, -0.6F},
            new float[]{3.2F, -72, -14, 1, 22, 0, 8, 5, -8, 1, 0.3F, -0.5F},
            new float[]{7, -16, 0, 4, 24, 0, 0, 2, 0, 0, 0, 0});
        g(LANZAR, 11F, 5.5F,
            new float[]{0, -110, 26, 10, 90, 0, -10, 0, 22, -2, 0.2F, 0.6F},
            new float[]{1.6F, -150, 40, 16, 98, 0, -20, -8, 40, -8, 0.3F, 1.6F},
            new float[]{3.2F, -116, -10, 4, 10, 0, 16, 12, -22, 5, 1, -1.8F},
            new float[]{4.8F, -38, -42, 0, 16, 0, 16, 19, -42, 8, 1.5F, -2.2F},
            new float[]{7.8F, -24, -18, 3, 34, 0, 6, 8, -16, 3, 0.7F, -0.8F},
            new float[]{11, -12, 0, 4, 20, -8, 0, 2, 0, 0, 0.1F, 0});
        g(SOLTAR, 8F, 4F,
            new float[]{0, -36, 4, 4, 66, 0, 0, 2, 8, 0, 0, 0.2F},
            new float[]{2.4F, -62, -8, 6, 10, 0, 8, 6, -12, 1, 0.3F, -0.7F},
            new float[]{8, -12, 0, 4, 20, -8, 0, 2, 0, 0, 0, 0});
    }

    // Trabajos: t va de 0 a 1 y vuelve a empezar. El golpe cae cerca de .5. Siempre con un solo brazo
    private static final float[][][] T = {null,
        { // pico
            {0, -86, -4, 4, 62, 0, 12, 2, 4, 0, 0.4F, 0},
            {0.26F, -150, 2, 6, 80, 0, -22, -9, 15, -3, -0.3F, 1.2F},
            {0.36F, -147, 1, 6, 72, 0, -20, -9, 14, -3, -0.3F, 1.2F},
            {0.5F, -76, -12, 2, 14, 0, 34, 16, -9, 3, 1.5F, -1},
            {0.6F, -68, -12, 2, 18, 0, 32, 18, -10, 3, 1.8F, -1.1F},
            {0.8F, -74, -8, 3, 44, 0, 22, 9, -3, 1, 0.9F, -0.4F}},
        { // hacha: de costado, girando la cintura
            {0, -78, 12, 6, 52, 0, 30, 4, 14, -2, 0.7F, 0.2F},
            {0.28F, -92, 50, 14, 58, 0, 10, 0, 42, -8, 0.8F, 0.9F},
            {0.37F, -92, 48, 14, 54, 0, 10, 1, 41, -8, 0.9F, 0.9F},
            {0.5F, -80, -8, 2, 12, 0, 56, 9, -16, 3, 1.5F, -1},
            {0.6F, -76, -16, 2, 16, 0, 54, 10, -21, 4, 1.6F, -1.1F},
            {0.8F, -76, -4, 4, 36, 0, 42, 6, -4, 1, 1.1F, -0.4F}},
        { // pala: clava, hace palanca y tira la tierra
            {0, -46, -6, 6, 46, 0, 40, 14, 6, 0, 1.4F, 0},
            {0.24F, -26, 6, 10, 70, 0, 36, 12, 18, -2, 1.2F, 0.9F},
            {0.44F, -56, -14, 2, 12, 0, 60, 25, -12, 2, 2.7F, -1.2F},
            {0.56F, -52, -14, 2, 16, 0, 52, 25, -12, 2, 2.8F, -1},
            {0.76F, -72, -22, 6, 50, 0, 24, 8, -20, -4, 1.2F, 0.2F}},
        { // azada
            {0, -78, -6, 4, 54, 0, 18, 8, 2, 0, 0.8F, 0},
            {0.28F, -126, -2, 6, 70, 0, -6, -2, 10, -2, 0.3F, 0.7F},
            {0.5F, -62, -14, 2, 10, 0, 48, 23, -8, 2, 2.1F, -1},
            {0.66F, -46, -10, 4, 40, 0, 42, 21, 0, 1, 1.9F, 0.2F},
            {0.84F, -64, -8, 4, 52, 0, 28, 12, 2, 0, 1.1F, 0.2F}},
        { // mano
            {0, -48, 2, 6, 84, -18, 0, 6, 6, 0, 0.6F, 0.1F},
            {0.24F, -32, 12, 10, 104, -22, 0, 5, 20, -1, 0.6F, 0.5F},
            {0.46F, -88, -10, 2, 12, -36, 0, 10, -18, 2, 1, -1},
            {0.58F, -84, -10, 3, 20, -34, 0, 10, -17, 2, 1, -0.9F},
            {0.8F, -58, -2, 5, 64, -22, 0, 7, -4, 0, 0.7F, -0.2F}},
        { // filo: cortar con la espada u otra cosa, corto y rapido
            {0, -74, 8, 6, 52, 0, 20, 3, 8, -1, 0.3F, 0.1F},
            {0.26F, -112, 28, 10, 64, 0, 0, -1, 24, -4, 0.2F, 0.6F},
            {0.48F, -72, -22, 2, 16, 0, 46, 9, -15, 3, 1, -1},
            {0.6F, -62, -32, 2, 24, 0, 44, 9, -20, 4, 1, -0.9F},
            {0.8F, -66, -10, 4, 42, 0, 30, 5, -4, 1, 0.6F, -0.3F}}};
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
