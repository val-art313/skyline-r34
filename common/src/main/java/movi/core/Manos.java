package movi.core;

import static movi.core.Mat.*;

/**
 * Las manos en primera persona. Cada mano se mueve con un giro desde el hombro, otro desde la muneca y un corrimiento,
 * en el espacio de la camara: x derecha, y arriba, -z adelante. Todo pensado para la derecha; la izquierda va espejada.
 */
public final class Manos {
    /** hombro x, y, z - muneca x, y, z - corrimiento x, y, z */
    public final float[] der = new float[9], izq = new float[9];
    /** Cuanto se ve la mano vacia que el juego normalmente no dibuja. */
    public float otra; private float otraS;
    /** Cuanto se esconde lo que lleva en las manos (colgado de un borde), y cuanto se ven los brazos en su lugar. */
    public float guarda;
    /** Alarga el brazo hacia el codo para que nunca se le vea el corte. */
    public float largo = 1;
    private float pesoY, vPesoY, ladeo;
    private static final float[][] TAJO = {{0, 6, -8, 0, 4, 0, -10, 0, .02F, 0}, {1.3F, 16, -20, 0, 14, 0, -34, 0, .06F, .04F}, {3.3F, 2, 24, 0, -66, 0, 44, -.04F, .14F, -.16F}, {5, -8, 38, 0, -80, 0, 62, -.08F, .14F, -.14F}, {7.5F, -12, 16, 0, -34, 0, 22, 0, .02F, -.04F}, {11, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
    private static final float[][] REVES = {{0, 0, 24, 0, -14, 0, 40, -.05F, 0, 0}, {1.3F, 4, 42, 0, -26, 0, 74, -.1F, .02F, .06F}, {3.3F, 6, 10, 0, -72, 0, -22, -.02F, .1F, -.2F}, {5, 4, -7, 0, -66, 0, -42, -.02F, .1F, -.17F}, {7.5F, -6, -8, 0, -28, 0, -18, 0, .02F, -.02F}, {11, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
    private static final float[][] HACHAZO = {{0, 14, 0, 0, 20, 0, 0, 0, .04F, 0}, {2, 32, 4, 0, 46, 0, -6, -.05F, .12F, .08F}, {4, -4, 14, 0, -82, 0, 10, -.08F, .14F, -.22F}, {6, -14, 16, 0, -92, 0, 12, -.08F, .13F, -.18F}, {9, -12, 6, 0, -40, 0, 4, 0, .02F, -.04F}, {13, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
    private static final float[][] PUNIO = {{0, 0, 0, 0, 0, 0, 0, 0, .02F, .05F}, {.9F, -3, -6, 0, 0, 0, 0, .04F, .02F, .2F}, {2.3F, 5, 14, 0, 4, 0, 0, -.12F, .1F, -.36F}, {3.4F, 4, 13, 0, 2, 0, 0, -.11F, .08F, -.31F}, {5.4F, 0, 4, 0, 0, 0, 0, 0, .02F, -.06F}, {8.5F, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
    private static final float[][] GANCHO = {{0, -8, 0, 0, 0, 0, 0, 0, -.1F, .05F}, {1.2F, -16, -4, 0, 0, 0, 0, .04F, -.24F, .16F}, {3, 14, 18, 0, 22, 0, 0, -.16F, .24F, -.26F}, {4.4F, 26, 20, 0, 34, 0, 0, -.18F, .3F, -.16F}, {6.6F, 4, 6, 0, 10, 0, 0, -.04F, .02F, 0}, {10, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
    private static final float[][] PONER = {{0, 2, 0, 0, 4, 0, 0, 0, .02F, .03F}, {1, 4, -4, 0, 10, 0, 0, .02F, .05F, .12F}, {2.6F, -3, 10, 0, -24, 0, 6, -.1F, .05F, -.36F}, {4, -5, 9, 0, -18, 0, 4, -.08F, .01F, -.28F}, {8, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
    private static final float[][] USAR = {{0, 0, 0, 0, 0, 0, 0, 0, .01F, 0}, {2, -2, 10, 0, -14, 0, 4, -.06F, .05F, -.24F}, {3.4F, -3, 8, 0, -10, 0, 3, -.05F, .03F, -.18F}, {7, 0, 0, 0, 0, 0, 0, 0, 0, 0}};
    private static final float[][] PICO = {{0, 8, 0, 0, 0, 0, 0, 0, .02F, 0}, {.42F, 26, -2, 0, 40, 0, -4, 0, .1F, .08F}, {.6F, -5, 8, 0, -58, 0, 4, -.05F, .12F, -.2F}, {.7F, -1, 7, 0, -44, 0, 3, -.04F, .02F, -.14F}, {1, 8, 0, 0, 0, 0, 0, 0, .02F, 0}};
    private static final float[][] HACHA = {{0, 6, -10, 0, 0, 0, -14, 0, .02F, 0}, {.42F, 10, -26, 0, 10, 0, -46, .04F, .04F, .08F}, {.6F, -2, 20, 0, -58, 0, 40, -.06F, .02F, -.2F}, {.7F, -1, 14, 0, -48, 0, 30, -.04F, .02F, -.14F}, {1, 6, -10, 0, 0, 0, -14, 0, .02F, 0}};
    private static final float[][] PALA = {{0, 0, 2, 0, -24, 0, 0, 0, 0, .06F}, {.36F, 4, 0, 0, -34, 0, 0, .02F, .06F, .18F}, {.56F, -8, 8, 0, -72, 0, 4, -.06F, -.06F, -.34F}, {.72F, 6, 6, 0, -30, 0, 14, -.04F, .06F, -.18F}, {1, 0, 2, 0, -24, 0, 0, 0, 0, .06F}};
    private static final float[][] MANO = {{0, 0, 0, 0, 0, 0, 0, 0, 0, .04F}, {.35F, -2, -4, 0, 0, 0, 0, .02F, 0, .16F}, {.62F, 4, 14, 0, 4, 0, 0, -.12F, .1F, -.34F}, {.82F, 1, 6, 0, 0, 0, 0, -.03F, .03F, -.1F}, {1, 0, 0, 0, 0, 0, 0, 0, 0, .04F}};
    private static final float[][] CORTAR = {{0, 8, -10, 0, 4, 0, -16, 0, .03F, .02F}, {.25F, 0, 26, 0, -62, 0, 46, -.05F, .02F, -.16F}, {.5F, 4, 36, 0, -26, 0, 66, -.08F, .02F, .02F}, {.75F, 2, -8, 0, -64, 0, -34, 0, .02F, -.16F}, {1, 8, -10, 0, 4, 0, -16, 0, .03F, .02F}};
    private static float[][] claves(int q) { return switch (q) { case Animo.TAJO -> TAJO; case Animo.REVES -> REVES; case Animo.HACHAZO -> HACHAZO; case Animo.PUNIO, Animo.CRUZADO -> PUNIO; case Animo.GANCHO -> GANCHO; case Animo.PONER -> PONER; case Animo.PICO -> PICO; case Animo.HACHA -> HACHA; case Animo.PALA -> PALA; case Animo.MANO -> MANO; case Animo.CORTAR -> CORTAR; default -> USAR; }; }
    private static void pone(float[] m, float[] k, float w) { for (int i = 0; i < 9; i++) m[i] += (k[i + 1] - m[i]) * w; }
    private static void suma(float[] m, float w, float... v) { for (int i = 0; i < 9; i++) m[i] += v[i] * w; }
    private static void lleva(float[] m, float w, float... v) { for (int i = 0; i < 9; i++) m[i] += (v[i] - m[i]) * w; }

    void calcular(Animo a, Animo.Datos d, float dt, int cualR, float wr, int cualG, float wg, boolean espejado) {
        java.util.Arrays.fill(der, 0); java.util.Arrays.fill(izq, 0); float t = d.tiempo, s = a.fase(), m = a.mov(), c = a.correr(); boolean z = d.zurdo; float[] prin = z ? izq : der, sec = z ? der : izq;
        // golpes primero; el paso y el peso se suman arriba
        if (wr > .002F) { boolean e = z != espejado(a, d); float[] q = e ? izq : der; pone(q, Animo.claves(a.faseR(), claves(cualR)), wr); if (cualR == Animo.MANO && !d.otraLlena) pone(e ? der : izq, Animo.claves((a.faseR() + .5F) % 1, MANO), wr); }
        if (wg > .002F) pone(espejado ? izq : der, Animo.claves(a.momento(), claves(cualG)), wg);
        // respirar, caminar, correr
        float r = sen(t * .085F) * (1 - m); for (int k = 0; k < 2; k++) { float[] q = k == 0 ? der : izq; float l = k == 0 ? 0 : .5F, v = sen((s + l) * 6.2831853F), w = cos((s + l) * 12.566371F), co = m * c, ca = m * (1 - c);
            suma(q, 1, .5F * r, 0, 0, 0, 0, .6F * r, 0, .006F * r, 0); suma(q, ca, 1.2F * w, 1.6F * v, 0, 1.5F * w, 0, 2 * v, .008F * v, .012F * w, .02F * v);
            suma(q, co, -3 + 5 * v, 5 + 5 * v, 0, -8 + 9 * v, 4, 7, -.03F + .02F * v, -.03F + .035F * w, .11F * v); }
        // el peso: la mano se atrasa al saltar y se hunde al caer al piso
        float meta = -entre(d.vy, -1.2F, .5F) * .11F * a.enAire() - a.golpazo() * .2F; for (float q = dt; q > 0; q -= .25F) { float h = Math.min(.25F, q); vPesoY += ((meta - pesoY) * .5F - vPesoY * .75F) * h; pesoY += vPesoY * h; } ladeo = sigue(ladeo, a.ladeo(), .3F, dt);
        for (int k = 0; k < 2; k++) { float[] q = k == 0 ? der : izq; float l = k == 0 ? 1 : -1; suma(q, 1, pesoY * 26, 0, 0, pesoY * 60, 0, -ladeo * .7F * l, ladeo * .0022F * l, pesoY, 0); suma(q, a.agache(), -2, 3, 0, 4, 0, 6, -.02F, -.015F, .02F); }
        float cu = a.cubierto(); if (cu > .002F) { float e = a.sacudon() * .12F, b = .008F * sen(t * .1F); if (d.manoLlena) lleva(prin, cu, 6, 16, 0, 4, 0, 62, -.12F, .16F + b, .02F + e); else lleva(prin, cu, 12, 8, 0, 62, 0, -12, -.26F, .06F + b, .16F + e); if (d.otraLlena) lleva(sec, cu, 6, 16, 0, 4, 0, 62, -.12F, .12F + b, .02F + e); else lleva(sec, cu, 12, 4, 0, 62, 0, -12, -.2F, .02F + b, .1F + e); }
        float co = a.cuelgue(), tr = a.trepada(), pa = a.enPared(); guarda = Math.max(co, tr); if (co > .002F) { float v = d.costado * .06F * cos(d.paso * 1.9F + t * .56F); lleva(der, co, 20, 2, 0, 14, 0, 0, .02F + v, .24F, -.1F); lleva(izq, co, 20, 2, 0, 14, 0, 0, .02F + v, .24F, -.1F); }
        if (tr > .002F) { float p = a.progreso, y = mezcla(.24F, -.5F, suave(p * 1.25F)), x = mezcla(20, -14, suave(p * 1.3F)); lleva(der, tr, x, 3, 0, 14 - 30 * p, 0, 0, .02F, y, -.1F); lleva(izq, tr, x, 3, 0, 14 - 30 * p, 0, 0, .02F, y, -.1F); }
        if (pa > .002F) lleva(der, pa, 10, 6, 0, 28, 0, 0, 0, .14F, -.2F);
        float o = Math.max(Math.max(cu, guarda), Math.max(m * c, Math.max(cualR == Animo.MANO ? wr : 0, cualG == Animo.CRUZADO || cualG == Animo.PUNIO || cualG == Animo.GANCHO ? wg : 0))); if (!d.manoLlena && pa > o) o = pa; otraS = sigue(otraS, o > .02F ? 1 : 0, .55F, dt); otra = suave(otraS); largo = 1 + .9F * Math.max(Math.max(cu, guarda), Math.max(cualR == Animo.MANO ? wr : 0, wg));
    }
    private static boolean espejado(Animo a, Animo.Datos d) { return a.otra(); }
}
