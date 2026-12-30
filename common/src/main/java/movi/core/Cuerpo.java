package movi.core;

import static movi.core.Mat.*;

/** El esqueleto: junta los angulos de cada articulacion y calcula donde queda cada parte, con los pies siempre en el piso. */
public final class Cuerpo {
    // Articulaciones. Angulos en grados y siempre "para adelante" positivo en brazos y piernas; dobleces positivos.
    public static final int CX = 0, CY = 1, CZ = 2, PX = 3, PY = 4, PZ = 5, TX = 6, TY = 7, TZ = 8, BD = 9, BDY = 10, BDZ = 11, CD = 12, BI = 13, BIY = 14, BIZ = 15, CI = 16,
        LD = 17, LDY = 18, LDZ = 19, RD = 20, LI = 21, LIY = 22, LIZ = 23, RI = 24, HD = 25, HI = 26, PISO = 27, KX = 28, KY = 29, KZ = 30, N = 31;
    /** Brazos y piernas: abrir hacia afuera es positivo en Z; girar hacia el medio es positivo en Y. */
    public final float[] a = new float[N];
    /** Metas en el espacio del modelo: mano o pie que tiene que llegar a un punto {x, y, z, peso}. Orden: mano D, mano I, pie D, pie I. */
    public final float[][] meta = new float[4][4];
    /** Hacia donde apunta el codo cuando la mano va a una meta. */
    public final float[][] codo = {{-.6F, .5F, .6F}, {.6F, .5F, .6F}};
    public float miraX, miraY, piso = 24;

    public void limpiar() { java.util.Arrays.fill(a, 0); for (float[] m : meta) m[3] = 0; }
    public static void mezclar(float[] a, float[] b, float t) { if (t <= 0) return; for (int i = 0; i < N; i++) a[i] += (b[i] - a[i]) * t; }
    /** La misma pose para zurdos. */
    public static void espejo(float[] a) {
        a[CX] = -a[CX]; a[PY] = -a[PY]; a[PZ] = -a[PZ]; a[TY] = -a[TY]; a[TZ] = -a[TZ]; a[KY] = -a[KY]; a[KZ] = -a[KZ];
        for (int i = 0; i < 4; i++) { float t = a[BD + i]; a[BD + i] = a[BI + i]; a[BI + i] = t; t = a[LD + i]; a[LD + i] = a[LI + i]; a[LI + i] = t; } float t = a[HD]; a[HD] = a[HI]; a[HI] = t;
    }

    public void armar(Pose s) {
        float[] pel = rot(a[PX], a[PY], a[PZ]), tor = por(pel, rot(a[TX], a[TY], a[TZ])); float cintura = -a[TX] * G; float[] q = new float[2];
        // piernas primero: dicen a que altura va la cadera
        float hx = a[CX], hy = 12, hz = a[CZ]; float[][] pies = new float[2][]; float bajo = -99; float[] giroP = rot(0, a[PY], a[PZ]);
        for (int k = 0; k < 2; k++) {
            int o = k == 0 ? LD : LI; float l = k == 0 ? -1 : 1; float[] m = por(giroP, rot(-a[o], -l * a[o + 1], -l * a[o + 2])); pies[k] = m; float[] c = v(giroP, l * 1.9F, 0, 0); float r = a[o + 3] * G;
            for (int e = -2; e <= 2; e += 4) for (int x = -2; x <= 2; x += 4) { Doblez.punto(12, e, r, Doblez.RODILLA, q); float[] w = v(m, x, q[0], q[1]); bajo = Math.max(bajo, c[1] + w[1]); }
        }
        hy += a[PISO] * (piso - 12 - bajo) + (1 - a[PISO]) * (piso - 24) + a[CY];
        for (int k = 0; k < 2; k++) {
            int o = k == 0 ? LD : LI; float l = k == 0 ? -1 : 1; float[] c = v(giroP, l * 1.9F, 0, 0), f = s.p[Pose.PIERNA_D + k]; f[0] = hx + c[0]; f[1] = hy + c[1]; f[2] = hz + c[2]; angulos(pies[k], f, 3); f[6] = a[o + 3] * G;
            float[] m = meta[2 + k]; if (m[3] > 0) llega(f, pies[k], m, 12, Doblez.RODILLA, new float[]{0, 0, 1}, 1);
        }
        // torso: la base se queda en la cadera y el cuello va donde lo lleve la espalda
        Doblez.punto(12, 0, cintura, Doblez.CINTURA, q); float[] b = v(tor, 0, q[0], q[1]); float nx = hx - b[0], ny = hy - b[1], nz = hz - b[2];
        float[] c = s.p[Pose.CUERPO]; c[0] = nx; c[1] = ny; c[2] = nz; angulos(tor, c, 3); c[6] = cintura;
        float[] h = s.p[Pose.CABEZA]; h[0] = nx; h[1] = ny; h[2] = nz; h[3] = (miraX + a[KX]) * G; h[4] = (miraY + a[KY]) * G; h[5] = a[KZ] * G; h[6] = 0;
        for (int k = 0; k < 2; k++) {
            int o = k == 0 ? BD : BI; float l = k == 0 ? -1 : 1; float[] m = por(tor, rot(-a[o], l * a[o + 1], -l * a[o + 2])), w = v(tor, l * 5, 2, -(k == 0 ? a[HD] : a[HI])), f = s.p[Pose.BRAZO_D + k];
            f[0] = nx + w[0]; f[1] = ny + w[1]; f[2] = nz + w[2]; angulos(m, f, 3); f[6] = -a[o + 3] * G; if (meta[k][3] > 0) llega(f, m, meta[k], 10, Doblez.CODO, codo[k], -1);
        }
    }
    /** Lleva la punta de un brazo o una pierna hasta la meta, doblando el codo o la rodilla lo justo. */
    private static void llega(float[] f, float[] antes, float[] m, float largo, float j, float[] polo, int signo) {
        float[] d = {m[0] - f[0], m[1] - f[1], m[2] - f[2]}; float dist = entre((float) Math.sqrt(punto(d, d)), 2.5F, largo - .02F), g = Doblez.angulo(dist, largo, j) * signo; float[] q = new float[2]; Doblez.punto(largo, 0, g, j, q);
        float[] t = uno(d), vl = uno(new float[]{0, q[0], q[1]}), wl = {0, -vl[2], vl[1]};
        float e = punto(polo, t); float[] w = uno(new float[]{polo[0] - e * t[0], polo[1] - e * t[1], polo[2] - e * t[2]}); if (signo > 0) { } float[] x = cruz(t, w);
        // columnas: a donde van los ejes x, v y w de la caja
        float[] r = new float[9]; float[] lx = {1, 0, 0}; for (int i = 0; i < 3; i++) for (int k = 0; k < 3; k++) r[i * 3 + k] = x[i] * lx[k] + t[i] * vl[k] + w[i] * wl[k];
        if (m[3] < 1) r = entreMatrices(antes, r, m[3]); angulos(r, f, 3); f[6] = mezcla(f[6], g, m[3]);
    }
    /** Mezcla dos orientaciones y la vuelve a enderezar. */
    static float[] entreMatrices(float[] a, float[] b, float t) {
        float[] m = new float[9]; for (int i = 0; i < 9; i++) m[i] = a[i] + (b[i] - a[i]) * t; float[] y = uno(new float[]{m[1], m[4], m[7]}), x = {m[0], m[3], m[6]}; float e = punto(x, y); x = uno(new float[]{x[0] - e * y[0], x[1] - e * y[1], x[2] - e * y[2]}); float[] z = cruz(x, y);
        return new float[]{x[0], y[0], z[0], x[1], y[1], z[1], x[2], y[2], z[2]};
    }
}
