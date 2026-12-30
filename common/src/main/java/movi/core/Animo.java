package movi.core;

import static movi.core.Cuerpo.*;
import static movi.core.Mat.*;

/** Decide como se mueve el cuerpo. Uno por jugador: se acuerda del paso, la inercia y el golpe que esta dando. */
public final class Animo {
    /** Que esta haciendo con las manos. */
    public static final int NADA = 0, TAJO = 1, REVES = 2, HACHAZO = 3, PUNIO = 4, CRUZADO = 5, GANCHO = 6, PONER = 7, USAR = 8, PICO = 9, HACHA = 10, PALA = 11, MANO = 12, CORTAR = 13;
    /** Que esta haciendo con el cuerpo. */
    public static final int LIBRE = 0, CUELGA = 1, TREPA = 2, PARED = 3;

    /** Lo que pasa en el juego en este cuadro. */
    public static final class Datos {
        public float tiempo, paso, vel, miraX, miraY, vy, adelante, costado, giro, nada, usoTicks;
        public boolean piso = true, agachado, corre, escalera, agua, sentado, cubre, zurdo, manoLlena, otraLlena, come, conEscudo, escudoIzq, estatico, planea;
        public int cuerpo; public float bordeY, bordeZ, compensa; public double alto;
    }

    private final float[] b = new float[N], q = new float[N]; private final Cuerpo c = new Cuerpo();
    private float antes = -1, pasoAntes, fase, wMov, wCorre, wAg, wAire, wEsc, wAgua, wSent, wCubre, wEscudo, wCuelga, wTrepa, wPared, wCome, wPlanea, wGolpe, incX, incZ, caida, impacto, impV, vyAntes, aireT, rec, recV, saltoLargo, faseEsc, sube, wQuieto;
    private double altoAntes = Double.NaN; private boolean pisoAntes = true; private int accion; private boolean otraMano; private float inicio = -99, ultimoRomper = -99, faseRomper, wRomper; private int cual;
    public float progreso; public final Manos manos = new Manos();

    /** Empieza un golpe o un gesto. Romper bloques es un ciclo: sigue mientras lleguen avisos. */
    public void accion(int que, boolean otra) {
        if (que == NADA) return; if (que >= PICO) { if (antes - ultimoRomper > 7) faseRomper = 0; ultimoRomper = antes; cual = que; otraMano = otra; return; }
        accion = que; otraMano = otra; inicio = antes;
    }
    /** Lo golpearon mientras se cubria. */
    public boolean enAccion() { return accion != NADA; }
    public void retroceso(float f) { recV += f; }
    public boolean rompiendo() { return wRomper > .05F; }
    public float cubierto() { return wCubre; } public float corriendo() { return wCorre * wMov * (1 - wAire); } public float colgado() { return Math.max(wCuelga, wTrepa); }

    // ---------------------------------------------------------------- curvas
    /** Curva cerrada que pasa por los pares (momento, valor). */
    static float ciclo(float s, float... k) {
        s -= (float) Math.floor(s); int n = k.length / 2, i = 0; while (i < n - 1 && k[(i + 1) * 2] <= s) i++; int h = (i + n - 1) % n, j = (i + 1) % n, l = (i + 2) % n;
        float a = k[i * 2], z = k[j * 2] + (j <= i ? 1 : 0), ant = k[h * 2] - (h >= i ? 1 : 0), sig = k[l * 2] + (l <= i ? 1 : 0), d = z - a, u = (s - a) / d, v0 = k[i * 2 + 1], v1 = k[j * 2 + 1];
        float m0 = (v1 - k[h * 2 + 1]) / (z - ant) * d, m1 = (k[l * 2 + 1] - v0) / (sig - a) * d, u2 = u * u, u3 = u2 * u; return (2 * u3 - 3 * u2 + 1) * v0 + (u3 - 2 * u2 + u) * m0 + (3 * u2 - 2 * u3) * v1 + (u3 - u2) * m1;
    }
    /** Fotogramas clave: cada fila es {momento, valores...}. Pasa suave por todos. */
    static float[] claves(float t, float[][] k) {
        int n = k.length, i = 0; if (t <= k[0][0]) return k[0]; if (t >= k[n - 1][0]) return k[n - 1]; while (k[i + 1][0] <= t) i++; float[] a = k[i], z = k[i + 1], h = k[Math.max(0, i - 1)], l = k[Math.min(n - 1, i + 2)], r = new float[a.length]; float d = z[0] - a[0], u = (t - a[0]) / d, u2 = u * u, u3 = u2 * u;
        for (int j = 1; j < a.length; j++) { float m0 = h == a ? 0 : freno(a[j] - h[j], z[j] - a[j], a[0] - h[0], d) * d, m1 = l == z ? 0 : freno(z[j] - a[j], l[j] - z[j], d, l[0] - z[0]) * d; r[j] = (2 * u3 - 3 * u2 + 1) * a[j] + (u3 - 2 * u2 + u) * m0 + (3 * u2 - 2 * u3) * z[j] + (u3 - u2) * m1; } return r;
    }
    /** Pendiente que no se pasa de largo en los picos. */
    private static float freno(float d0, float d1, float t0, float t1) { float a = d0 / t0, b = d1 / t1; return a * b <= 0 ? 0 : 2 * a * b / (a + b); }
    private static float onda(float s) { return sen(s * 6.2831853F); } private static float ondac(float s) { return cos(s * 6.2831853F); }

    // ---------------------------------------------------------------- posturas
    private static void parado(float[] a, float t) {
        float r = sen(t * .085F), v = sen(t * .019F); a[PISO] = 1; a[CX] = v * .45F; a[PZ] = v * 1.4F; a[TZ] = -v * 1.8F; a[TX] = 2.5F + r * .8F; a[PX] = -1;
        a[BD] = 1 - r * .8F; a[BDZ] = 5 + r * .9F; a[CD] = 13 + r * 2; a[BI] = 3 - r * .8F; a[BIZ] = 5 + r * .9F; a[CI] = 15 + r * 2; a[LD] = 1; a[LDZ] = 2.5F; a[LDY] = 5; a[RD] = 5 + v * 2; a[LI] = 5; a[LIZ] = 2.5F; a[LIY] = 5; a[RI] = 7 - v * 2; a[KX] = r * .6F;
    }
    private static void camina(float[] a, float s, float f) {
        float d = s, i = s + .5F; a[PISO] = 1;
        a[LD] = f * ciclo(d, 0, 27, .12F, 23, .3F, 4, .5F, -20, .6F, -21, .72F, 4, .85F, 28, .95F, 30); a[RD] = 4 + f * ciclo(d, 0, 2, .12F, 14, .3F, 6, .5F, 12, .62F, 42, .73F, 56, .85F, 32, .96F, 3);
        a[LI] = f * ciclo(i, 0, 27, .12F, 23, .3F, 4, .5F, -20, .6F, -21, .72F, 4, .85F, 28, .95F, 30); a[RI] = 4 + f * ciclo(i, 0, 2, .12F, 14, .3F, 6, .5F, 12, .62F, 42, .73F, 56, .85F, 32, .96F, 3);
        float z = ondac(s - .03F), y = onda(s); a[BD] = 2 - 25 * z * f; a[BI] = 2 + 25 * z * f; a[CD] = 16 + (6 - 13 * z) * f; a[CI] = 16 + (6 + 13 * z) * f; a[BDZ] = a[BIZ] = 5; a[BDY] = 4 - 5 * z * f; a[BIY] = 4 + 5 * z * f;
        a[PY] = -7 * z * f; a[TY] = 13 * z * f; a[PZ] = -2.5F * y * f; a[TZ] = 4 * y * f; a[CX] = -.7F * y * f; a[PX] = 2 * f; a[TX] = 3 + 2 * f + 1.2F * ondac(s * 2) * f; a[LDY] = a[LIY] = 4; a[LDZ] = a[LIZ] = 1; a[KZ] = -1.2F * y * f; a[KX] = 1.2F * ondac(s * 2 + .1F) * f;
    }
    private static final float[] CADERA = {0, 38, .1F, 30, .22F, 6, .36F, -25, .46F, -34, .6F, 6, .74F, 54, .86F, 61, .95F, 49}, RODI = {0, 20, .12F, 40, .24F, 30, .36F, 16, .47F, 58, .6F, 106, .7F, 108, .84F, 58, .95F, 24};
    private static void corre(float[] a, float s, float f) {
        a[PISO] = 1; a[LD] = f * ciclo(s, CADERA); a[RD] = 6 + f * ciclo(s, RODI); a[LI] = f * ciclo(s + .5F, CADERA); a[RI] = 6 + f * ciclo(s + .5F, RODI);
        float z = ondac(s - .04F), y = onda(s), v = Math.max(0, ondac(2 * (s - .435F))); a[CY] = -2.4F * f * v * (float) Math.sqrt(v);
        a[BD] = 4 - 50 * z * f; a[BI] = 4 + 50 * z * f; a[CD] = 84 - 16 * z * f; a[CI] = 84 + 16 * z * f; a[BDZ] = 7 + 4 * z; a[BIZ] = 7 - 4 * z; a[BDY] = 10 - 14 * z * f; a[BIY] = 10 + 14 * z * f; a[HD] = -1.2F * z * f; a[HI] = 1.2F * z * f;
        a[PY] = -11 * z * f; a[TY] = 22 * z * f; a[PZ] = -3 * y * f; a[TZ] = 5 * y * f; a[CX] = -.5F * y * f; a[PX] = 7 * f; a[TX] = 6 + 6 * f + 2 * ondac(s * 2) * f; a[KX] = 2 * ondac(s * 2 + .1F) * f; a[KZ] = -1.5F * y * f;
    }
    private void agachado(float[] a, float s, float f, float t) {
        float r = sen(t * .085F), z = ondac(s); a[PISO] = 0; a[CY] = 4.3F + r * .12F - .5F * f * Math.abs(onda(s)); a[CZ] = 1.6F; a[CX] = -.6F * onda(s) * f; a[PX] = 17; a[TX] = 19 + r * .6F; a[PY] = -4 - 5 * z * f; a[TY] = 6 + 9 * z * f; a[LD] = 50; a[RD] = 88; a[LI] = 50; a[RI] = 88;
        a[BD] = 22 - 10 * z * f; a[BI] = 26 + 10 * z * f; a[CD] = 42 + r * 2; a[CI] = 48 + r * 2; a[BDZ] = 12; a[BIZ] = 12; a[BDY] = 12; a[BIY] = 12;
        for (int k = 0; k < 2; k++) { float u = s + k * .5F; u -= (float) Math.floor(u); float pz, py = 0; if (u < .6F) pz = -5 + 10.5F * u / .6F; else { float w = (u - .6F) / .4F; pz = 5.5F - 10.5F * suave(w); py = 3.2F * sen(w * 3.1416F); } float[] m = c.meta[2 + k]; m[0] = (k == 0 ? -1 : 1) * 2.5F; m[1] = c.piso - py * f; m[2] = mezcla(k == 0 ? 4 : -3, pz + 1, f); }
    }
    private void aire(float[] a, float vy, float t, float largo) {
        float cae = suave((.1F - vy) / .5F), lejos = suave((t - 9) / 12), m = sen(t * .55F), n = cos(t * .55F); a[PISO] = 0;
        a[LD] = mezcla(46, 20, cae); a[RD] = mezcla(68, 34, cae) + lejos * 10 * m; a[LI] = mezcla(-6, -8, cae); a[RI] = mezcla(28, 40, cae) - lejos * 10 * m; a[LDZ] = 2 + 5 * cae; a[LIZ] = 2 + 5 * cae; a[LDY] = a[LIY] = 5;
        a[BD] = mezcla(26, 14, cae) + lejos * 26 * m; a[BI] = mezcla(34, 20, cae) - lejos * 26 * m; a[BDZ] = mezcla(18, 50, cae) + lejos * (22 + 14 * n); a[BIZ] = mezcla(20, 52, cae) + lejos * (22 - 14 * n); a[CD] = mezcla(44, 30, cae); a[CI] = mezcla(48, 32, cae); a[TX] = mezcla(4, 9, cae); a[PX] = mezcla(6, -3, cae); a[TZ] = lejos * 5 * m;
        if (largo > 0) { float[] l = q; java.util.Arrays.fill(l, 0); l[LD] = 66 - 10 * cae; l[RD] = 58 - 26 * cae; l[LI] = -40; l[RI] = 52 - 14 * cae; l[BD] = -38; l[CD] = 64; l[BI] = 60 - 18 * cae; l[CI] = 72; l[BDZ] = 14 + 18 * cae; l[BIZ] = 12 + 18 * cae; l[PX] = 9; l[TX] = 10; l[PY] = 9; l[TY] = -17; if (saltoLargo < 0) espejo(l); mezclar(a, l, largo * (1 - lejos)); }
    }
    private static void escalera(float[] a, float s) {
        float z = ondac(s), r = .5F + .5F * z, o = 1 - r; a[PISO] = 0; a[CZ] = 1.5F; a[PX] = 4; a[TX] = 2; a[TY] = 7 * z; a[PZ] = 4 * z; a[TZ] = -6 * z;
        a[BD] = 82 + 66 * r; a[CD] = 88 - 62 * r; a[BI] = 82 + 66 * o; a[CI] = 88 - 62 * o; a[BDZ] = a[BIZ] = 6; a[BDY] = a[BIY] = 4; a[LD] = 26 + 52 * o; a[RD] = 34 + 62 * o; a[LI] = 26 + 52 * r; a[RI] = 34 + 62 * r; a[LDZ] = a[LIZ] = 4; a[LDY] = a[LIY] = 8;
    }
    private void cuelga(float[] a, float t, float f, Datos d) {
        float v = sen(t * .1F), w = ondac(f); a[PISO] = 0; a[TX] = -4; a[PX] = 6 + v; a[TZ] = v * 1.2F + 4 * w * d.costado; a[PZ] = -v * 1.5F; a[CZ] = 1.6F; a[LD] = 12 + 2 * v; a[RD] = 30; a[LI] = 2 - 2 * v; a[RI] = 18; a[LDZ] = a[LIZ] = 4; a[BD] = a[BI] = 165; a[CD] = a[CI] = 12; a[KX] = -8;
        manosAlBorde(d, 1); c.meta[0][0] += d.costado * 1.6F * w; c.meta[1][0] -= d.costado * 1.6F * w;
    }
    private void manosAlBorde(Datos d, float w) { for (int k = 0; k < 2; k++) { float[] m = c.meta[k]; m[0] = (k == 0 ? -1 : 1) * 5.6F; m[1] = d.bordeY - .6F; m[2] = d.bordeZ - 1.4F; m[3] = w; } }
    /** p de 0 (colgado) a 1 (parado arriba). */
    private void trepa(float[] a, float p, Datos d) {
        float[] k = claves(p, new float[][]{ // p, pelvis, torso, brazos, codos, pierna D, rodilla D, pierna I, rodilla I, giro
            {0, 6, -4, 165, 12, 20, 34, 8, 24, 0}, {.3F, 10, 14, 95, 70, 22, 54, 8, 30, 5}, {.52F, 22, 32, 48, 42, 70, 112, 4, 28, 9}, {.74F, 22, 32, 26, 26, 106, 120, 16, 52, 7}, {1, 8, 12, 14, 26, 24, 40, 10, 30, 0}});
        a[PISO] = 0; a[PX] = k[1]; a[TX] = k[2]; a[BD] = a[BI] = k[3]; a[CD] = a[CI] = k[4]; a[LD] = k[5]; a[RD] = k[6]; a[LI] = k[7]; a[RI] = k[8]; a[TY] = k[9]; a[PY] = -k[9]; a[BDZ] = a[BIZ] = 10; a[LDZ] = 6; a[LDY] = 14; a[CZ] = 2.6F * (1 - suave((p - .4F) / .4F));
        manosAlBorde(d, 1 - suave((d.bordeY - 11) / 6)); for (int i = 0; i < 2; i++) c.codo[i][1] = .4F - p;
    }
    private void pared(float[] a, float t) {
        float v = sen(t * .5F); a[PISO] = 0; a[PX] = -6; a[TX] = 8; a[TY] = 14; a[LD] = 46 + v; a[RD] = 74; a[LI] = 26 - v; a[RI] = 58; a[LDZ] = 6; a[LIZ] = 8; a[LDY] = a[LIY] = 10; a[BD] = 100 + v * 2; a[CD] = 40; a[BDZ] = 8; a[BI] = 26; a[BIZ] = 48; a[CI] = 36; a[CZ] = 3.6F;
    }
    private void agua(float[] a, float t) { float v = sen(t * .22F), w = cos(t * .22F); a[PISO] = 0; a[PX] = 8; a[TX] = 6; a[LD] = 24 + 20 * v; a[RD] = 40 - 14 * w; a[LI] = 24 - 20 * v; a[RI] = 40 + 14 * w; a[LDZ] = a[LIZ] = 8; a[BD] = a[BI] = 38; a[BDZ] = 34 + 16 * w; a[BIZ] = 34 + 16 * w; a[BDY] = -8 + 26 * v; a[BIY] = -8 + 26 * v; a[CD] = a[CI] = 40 + 8 * v; }
    private void planea(float[] a, float t, float f) { float v = sen(t * .11F); a[PISO] = 0; a[PX] = 5 + 26 * f; a[TX] = 4 + 6 * f; a[LD] = 4 - 24 * f + v * 2; a[RD] = 18 + 6 * v; a[LI] = -6 - 26 * f - v * 2; a[RI] = 26 - 6 * v; a[LDZ] = a[LIZ] = 3; a[BD] = 8 - 34 * f; a[BI] = 8 - 34 * f; a[BDZ] = a[BIZ] = 20 + 3 * v; a[CD] = a[CI] = 24; a[CY] = v * .5F; }
    private static void sentado(float[] a, float t) { float r = sen(t * .085F); a[PISO] = 0; a[TX] = 5 + r * .7F; a[PX] = -2; a[LD] = a[LI] = 80; a[RD] = a[RI] = 66; a[LDY] = a[LIY] = 17; a[LDZ] = a[LIZ] = 2; a[BD] = a[BI] = 32; a[CD] = a[CI] = 34; a[BDY] = a[BIY] = 6; a[BDZ] = a[BIZ] = 4; }

    // ---------------------------------------------------------------- golpes: momento, giro torso, inclinacion, brazo (alto, adentro, codo), otro brazo (alto, adentro, codo), hombro, rodillas
    private static final float[][] K_TAJO = {{0, 8, 0, 70, -12, 60, 20, 10, 50, 0, 4}, {1.3F, 26, -5, 132, -38, 62, 34, 12, 70, -1, 8}, {3.3F, -26, 12, 66, 34, 8, -8, 0, 62, 1.6F, 16}, {5, -36, 15, 30, 58, 16, -20, 0, 66, 1.4F, 16}, {7.5F, -20, 8, 14, 34, 34, 4, 4, 48, .4F, 8}, {11, 0, 2, 2, 4, 16, 4, 4, 18, 0, 0}};
    private static final float[][] K_REVES = {{0, -20, 6, 50, 40, 60, 10, 10, 50, 0, 8}, {1.3F, -32, 6, 82, 74, 84, 26, 10, 70, 0, 12}, {3.3F, 20, 6, 84, -30, 8, 12, -14, 40, 1, 14}, {5, 32, 4, 64, -54, 14, -4, -20, 36, 0, 12}, {7.5F, 16, 3, 28, -26, 28, 2, -4, 30, 0, 6}, {11, 0, 2, 2, 4, 16, 4, 4, 18, 0, 0}};
    private static final float[][] K_HACHAZO = {{0, 4, -4, 100, 6, 60, 80, 14, 70, 0, 6}, {2, 14, -15, 176, 6, 66, 158, 20, 78, -.6F, 2}, {4, -12, 26, 64, 16, 4, 52, 30, 24, 1.6F, 26}, {6, -14, 34, 24, 14, 10, 18, 26, 26, 1, 30}, {9, -6, 14, 12, 8, 28, 10, 10, 34, 0, 12}, {13, 0, 2, 2, 4, 16, 4, 4, 18, 0, 0}};
    private static final float[][] K_PUNIO = {{0, 8, 2, 44, 4, 100, 46, 18, 108, 0, 6}, {.9F, 18, 3, 34, 0, 122, 54, 22, 116, -1, 10}, {2.3F, -32, 9, 90, 14, 3, 56, 24, 118, 2.4F, 12}, {3.4F, -30, 8, 84, 14, 14, 56, 24, 116, 1.8F, 12}, {5.4F, -6, 4, 48, 8, 92, 42, 16, 98, 0, 8}, {8.5F, 0, 2, 2, 4, 16, 4, 4, 18, 0, 0}};
    private static final float[][] K_GANCHO = {{0, 14, 8, 10, 4, 70, 50, 20, 100, 0, 14}, {1.2F, 28, 18, -14, 0, 84, 58, 22, 112, -1.6F, 30}, {3, -26, -8, 104, 22, 82, 44, 22, 112, 1.8F, 0}, {4.4F, -30, -10, 132, 26, 74, 40, 20, 106, 1.8F, 0}, {6.6F, -8, 0, 50, 10, 64, 26, 12, 70, 0, 6}, {10, 0, 2, 2, 4, 16, 4, 4, 18, 0, 0}};
    private static final float[][] K_PONER = {{0, 4, 2, 30, 6, 70, 8, 6, 30, 0, 4}, {1, 10, 0, 44, 6, 88, 12, 8, 40, -.6F, 6}, {2.6F, -16, 12, 74, 10, 6, -10, 4, 34, 2, 16}, {4, -14, 11, 68, 8, 10, -8, 4, 32, 1.6F, 14}, {8, 0, 2, 2, 4, 16, 4, 4, 18, 0, 0}};
    private static final float[][] K_USAR = {{0, 2, 1, 24, 6, 50, 4, 4, 20, 0, 0}, {2, -10, 5, 66, 12, 18, 0, 4, 22, 1, 4}, {3.4F, -8, 4, 58, 10, 26, 0, 4, 22, .8F, 3}, {7, 0, 2, 2, 4, 16, 4, 4, 18, 0, 0}};
    // Romper bloques: ciclos de 0 a 1
    private static final float[][] K_PICO = {{0, 6, 4, 70, 8, 40, 58, 26, 54, 0, 12}, {.42F, 14, -14, 158, 4, 72, 138, 22, 86, -.6F, 4}, {.6F, -10, 22, 66, 14, 8, 56, 32, 20, 1.6F, 20}, {.7F, -8, 18, 58, 12, 16, 50, 30, 30, 1.2F, 20}, {1, 6, 4, 70, 8, 40, 58, 26, 54, 0, 12}};
    private static final float[][] K_HACHA = {{0, 18, 4, 76, -16, 44, 60, 46, 60, 0, 10}, {.42F, 40, -2, 98, -44, 62, 72, 62, 72, -1, 8}, {.6F, -22, 12, 72, 26, 8, 60, 18, 30, 1.8F, 18}, {.7F, -18, 11, 70, 20, 16, 58, 22, 38, 1.4F, 18}, {1, 18, 4, 76, -16, 44, 60, 46, 60, 0, 10}};
    private static final float[][] K_PALA = {{0, 14, 12, 26, 10, 72, 56, 24, 40, -.6F, 16}, {.36F, 20, 8, 14, 8, 92, 48, 22, 58, -1.6F, 12}, {.56F, -12, 30, 56, 12, 14, 66, 28, 8, 2.2F, 30}, {.72F, -4, 20, 58, 12, 42, 74, 28, 30, 1, 22}, {1, 14, 12, 26, 10, 72, 56, 24, 40, -.6F, 16}};
    private static final float[][] K_MANO = {{0, 12, 6, 40, 6, 110, 78, 14, 22, 0, 12}, {.12F, 18, 8, 34, 4, 122, 88, 14, 4, -1.4F, 14}, {.35F, 4, 7, 40, 6, 112, 50, 12, 90, 0, 12}, {.5F, -12, 6, 78, 14, 22, 40, 6, 110, 1, 12}, {.62F, -18, 8, 88, 14, 4, 34, 4, 122, 2, 14}, {.85F, -4, 7, 50, 12, 90, 40, 6, 112, 0, 12}, {1, 12, 6, 40, 6, 110, 78, 14, 22, 0, 12}};
    private static final float[][] K_CORTAR = {{0, 10, 6, 74, -16, 48, 16, 10, 48, 0, 8}, {.25F, -22, 9, 60, 40, 14, 4, 6, 52, 1, 12}, {.5F, -26, 6, 76, 56, 60, 14, 8, 54, 0, 10}, {.75F, 18, 5, 78, -34, 14, 10, 0, 44, .6F, 12}, {1, 10, 6, 74, -16, 48, 16, 10, 48, 0, 8}};
    static float[][] claves(int que) { return switch (que) { case TAJO -> K_TAJO; case REVES -> K_REVES; case HACHAZO -> K_HACHAZO; case PUNIO, CRUZADO -> K_PUNIO; case GANCHO -> K_GANCHO; case PONER -> K_PONER; case PICO -> K_PICO; case HACHA -> K_HACHA; case PALA -> K_PALA; case MANO -> K_MANO; case CORTAR -> K_CORTAR; default -> K_USAR; }; }
    static float dura(int que) { float[][] k = claves(que); return k[k.length - 1][0]; }
    /** Los que usan las dos manos sueltan la otra si esta ocupada. */
    static boolean dosManos(int que) { return que == HACHAZO || que == PICO || que == HACHA || que == PALA; }

    /** Con el brazo estirado la muneca apunta la herramienta hacia adelante. */
    private static float muneca(int que, float codo) { float f = que == TAJO || que == REVES || que == HACHAZO || que == CORTAR ? 62 : que == PALA ? 78 : que == PICO || que == HACHA ? 34 : 0; return f * suave((58 - codo) / 48); }
    private void golpe(float[] a, float[] k, float w, boolean espejado, boolean otraLlena, boolean dos, float x) {
        if (w <= 0) return; if (espejado) espejo(a); float mira = x * .72F, ow = otraLlena && dos ? w * .3F : w;
        a[TY] += (k[1] - a[TY] * .6F) * w; a[PY] += -k[1] * .22F * w; a[TX] += (k[2] + Math.max(0, x) * .16F) * w; a[HD] = mezcla(a[HD], k[9], w); a[HI] = mezcla(a[HI], -k[9] * .6F, w);
        a[BD] = mezcla(a[BD], k[3] - mira + k[2] * .4F, w); a[BDY] = mezcla(a[BDY], k[4], w); a[BDZ] = mezcla(a[BDZ], 4, w); a[CD] = mezcla(a[CD], Math.max(0, k[5]), w); a[BI] = mezcla(a[BI], k[6] - (dos ? mira : mira * .3F), ow); a[BIY] = mezcla(a[BIY], k[7], ow); a[BIZ] = mezcla(a[BIZ], 6, ow); a[CI] = mezcla(a[CI], k[8], ow); flexion(a, k[10] * w); if (espejado) espejo(a);
    }
    /** Afirma las rodillas: baja la cadera sin mover los pies. */
    private static void flexion(float[] a, float g) { float w = g * a[PISO]; a[LD] += w * .5F + w * .12F; a[RD] += w; a[LI] += w * .5F - w * .12F; a[RI] += w; }

    // ---------------------------------------------------------------- todo junto
    public void calcular(Datos d, Pose s) {
        float dt = antes < 0 ? 0 : entre(d.tiempo - antes, 0, 4); boolean corte = antes >= 0 && (d.tiempo - antes > 40 || d.tiempo - antes < -5); if (dt > 0 || antes < 0 || corte) antes = d.tiempo; if (corte) { dt = 4; inicio = -99; ultimoRomper = -99; }
        float dp = d.paso - pasoAntes; pasoAntes = d.paso; if (dp < 0 || dp > 5) dp = 0; float atras = d.adelante < -.03F && d.vel > .1F ? -1 : 1; float s1 = sigue(sube, atras, .35F, dt); sube = sube == 0 ? 1 : s1; fase += dp * .10603F * Mat.mezcla(1, 1.8F, wAg) * (sube < 0 ? -1 : 1);
        float mv = entre(d.vel, 0, 1); wMov = sigue(wMov, mv, .8F, dt); wCorre = sigue(wCorre, d.corre && !d.agachado ? 1 : 0, .28F, dt); wAg = sigue(wAg, d.agachado && d.cuerpo == LIBRE ? 1 : 0, .42F, dt);
        boolean suelto = !d.piso && !d.escalera && !d.agua && !d.sentado && d.cuerpo == LIBRE && !d.planea; if (!d.piso && pisoAntes) { aireT = 0; saltoLargo = d.corre && d.vel > .5F ? (((fase % 1) + 1) % 1 > .3F && ((fase % 1) + 1) % 1 < .8F ? 1 : -1) : 0; }
        if (!d.piso) { aireT += dt; if (d.vy < caida) caida = d.vy; } else { if (!pisoAntes && !d.agua && !d.escalera && caida < -.1F) impV += entre((-caida - .08F) * 1.25F, 0, 1.15F); caida = 0; } pisoAntes = d.piso;
        for (float r = dt; r > 0; r -= .25F) { float h = Math.min(.25F, r); impV += (-.19F * impacto - .62F * impV) * h; impacto = Math.max(-.12F, impacto + impV * h); recV += (-.5F * rec - .8F * recV) * h; rec += recV * h; }
        wAire = sigue(wAire, suelto ? 1 : 0, suelto ? .55F : .8F, dt); wEsc = sigue(wEsc, d.escalera && !d.piso ? 1 : 0, .5F, dt); wAgua = sigue(wAgua, d.agua && !d.piso && d.nada < .1F ? 1 : 0, .25F, dt); wSent = d.sentado ? 1 : sigue(wSent, 0, .5F, dt); wPlanea = sigue(wPlanea, d.planea && !d.agua && d.cuerpo == LIBRE ? 1 : 0, .25F, dt);
        wCubre = sigue(wCubre, d.cubre ? 1 : 0, .6F, dt); wEscudo = sigue(wEscudo, d.conEscudo ? 1 : 0, .6F, dt); wCome = sigue(wCome, d.come ? 1 : 0, .5F, dt); wCuelga = sigue(wCuelga, d.cuerpo == CUELGA ? 1 : 0, .6F, dt); wTrepa = sigue(wTrepa, d.cuerpo == TREPA ? 1 : 0, .7F, dt); wPared = sigue(wPared, d.cuerpo == PARED ? 1 : 0, .6F, dt);
        float subio = Double.isNaN(altoAntes) ? 0 : (float) (d.alto - altoAntes); altoAntes = d.alto; if (Math.abs(subio) < 2) faseEsc += subio * .62F;
        incX = sigue(incX, entre(d.adelante, -.3F, .35F), .22F, dt); incZ = sigue(incZ, -entre((d.cuerpo == LIBRE ? d.costado * 26 : 0) + d.giro * entre(d.vel, 0, 1) * (d.corre ? .5F : .28F), -11, 11), .2F, dt);

        c.limpiar(); c.miraX = d.miraX; c.miraY = d.miraY; c.piso = 24 - d.compensa; float t = d.tiempo; float[] a = c.a; for (int k = 0; k < 2; k++) c.codo[k][1] = .5F;
        parado(a, t); float m = suave(wMov * 1.7F); if (m > .001F) { float f = entre(.35F + wMov * .85F, 0, 1.12F); java.util.Arrays.fill(b, 0); camina(b, fase, f); if (wCorre > .001F) { float[] r = q; java.util.Arrays.fill(r, 0); corre(r, fase, entre(.3F + wMov * .75F, 0, 1.05F)); mezclar(b, r, wCorre); } mezclar(a, b, m); if (sube < 0) { a[TX] -= 6 * m; a[PX] -= 5 * m; } }
        if (wAg > .001F) { java.util.Arrays.fill(b, 0); agachado(b, fase, suave(wMov * 4), t); mezclar(a, b, wAg); c.meta[2][3] = c.meta[3][3] = wAg * (1 - wAire); }
        a[TX] += incX * 14 * m * (1 - wAg); a[PX] += incX * 10 * m * (1 - wAg); a[PZ] += incZ * .5F; a[TZ] += incZ * .6F;
        if (wAire > .001F) { java.util.Arrays.fill(b, 0); aire(b, d.vy, aireT, saltoLargo == 0 ? 0 : 1); mezclar(a, b, wAire * suave(aireT / 2 + .35F)); }
        if (impacto > .002F) { float g = Math.min(1, impacto); flexion(a, g * 88); a[TX] += 24 * g; a[PX] += 14 * g; a[BDZ] += 26 * g; a[BIZ] += 26 * g; a[BD] += 12 * g; a[BI] += 12 * g; a[KX] += 6 * g; if (wAg > 0) a[CY] += g * 1.6F * wAg; }
        if (wAgua > .001F) { java.util.Arrays.fill(b, 0); agua(b, t); mezclar(a, b, wAgua); } if (wPlanea > .001F) { java.util.Arrays.fill(b, 0); planea(b, t, entre(Math.abs(d.adelante) * 2.6F, 0, 1)); mezclar(a, b, wPlanea); }
        if (wEsc > .001F) { java.util.Arrays.fill(b, 0); escalera(b, faseEsc); mezclar(a, b, wEsc); } if (wSent > .001F) { java.util.Arrays.fill(b, 0); sentado(b, t); mezclar(a, b, wSent); }

        // manos: comer, escudo, cubrirse, romper, golpes
        boolean z = d.zurdo; if (wCome > .001F) { float j = sen(d.usoTicks * 1.55F), w = wCome; if (z) espejo(a); a[BD] = mezcla(a[BD], 66 - d.miraX * .5F + 2 * j, w); a[BDY] = mezcla(a[BDY], 34, w); a[CD] = mezcla(a[CD], 104 + 7 * j, w); a[KX] += (5 + 3 * j) * w; a[TX] += 3 * w; if (z) espejo(a); }
        if (wEscudo > .001F) { float w = wEscudo; boolean i = d.escudoIzq; if (i) espejo(a); float x = entre(d.miraX, -60, 30); a[TY] += (-20 - a[TY] * .5F) * w; a[PY] += 6 * w; a[TX] += 9 * w; a[BD] = mezcla(a[BD], 34 - x * .8F + rec * 8, w); a[BDY] = mezcla(a[BDY], 34, w); a[BDZ] = mezcla(a[BDZ], 6, w); a[CD] = mezcla(a[CD], 38, w); a[HD] = mezcla(a[HD], 1.4F - rec * 2, w); a[BI] = mezcla(a[BI], -6, w); a[CI] = mezcla(a[CI], 66, w); a[BIZ] = mezcla(a[BIZ], 14, w); flexion(a, 17 * w); a[LD] += 9 * w * a[PISO]; a[LI] -= 11 * w * a[PISO]; a[RI] += 8 * w * a[PISO]; if (i) espejo(a); }
        if (wCubre > .001F) { float w = wCubre, x = entre(d.miraX, -50, 40) * .6F; a[TX] += (14 - rec * 16) * w; a[TY] *= 1 - .7F * w; a[BD] = mezcla(a[BD], 84 - x, w); a[BI] = mezcla(a[BI], 92 - x, w); a[BDY] = mezcla(a[BDY], 20, w); a[BIY] = mezcla(a[BIY], 24, w); a[BDZ] = mezcla(a[BDZ], -2, w); a[BIZ] = mezcla(a[BIZ], -2, w); a[CD] = mezcla(a[CD], 98, w); a[CI] = mezcla(a[CI], 92, w); a[HD] = mezcla(a[HD], 1.6F - rec * 2, w); a[HI] = mezcla(a[HI], 2.2F - rec * 2, w); a[KX] += 7 * w; flexion(a, (20 + rec * 12) * w); a[LI] += 9 * w * a[PISO]; a[LD] -= 10 * w * a[PISO]; a[RD] += 6 * w * a[PISO]; }
        boolean rompe = t - ultimoRomper < 7 && ultimoRomper > -90; wRomper = sigue(wRomper, rompe ? 1 : 0, rompe ? .9F : .35F, dt); if (rompe) faseRomper += dt / (cual == MANO ? 11 : cual == CORTAR ? 12 : 9); float[] kr = null, kg = null; float wr = wRomper * (1 - colgado()), wg = 0; float gt = t - inicio;
        if (wr > .002F) { kr = claves(faseRomper - (float) Math.floor(faseRomper), claves(cual)); golpe(a, kr, wr, z != otraMano, d.otraLlena, dosManos(cual), entre(d.miraX, -80, 80)); }
        boolean esp = z != (accion == CRUZADO || otraMano); if (accion != NADA && gt >= 0 && gt < dura(accion) && !d.cubre) { float l = dura(accion); wg = suave(gt / 1.1F + .25F) * (1 - suave((gt - l * .62F) / (l * .38F))) * (1 - colgado()); kg = claves(gt, claves(accion)); golpe(a, kg, wg, esp, d.otraLlena, dosManos(accion), entre(d.miraX, -80, 80)); } else if (gt >= dura(accion)) accion = NADA;

        float col = Math.max(wCuelga, Math.max(wTrepa, wPared)); if (wPared > .001F) { java.util.Arrays.fill(b, 0); pared(b, t); mezclar(a, b, wPared); if (d.cuerpo == PARED) { float[] h = c.meta[0]; h[0] = -5.4F; h[1] = 1.5F; h[2] = d.bordeZ + .4F; h[3] = wPared; } }
        if (wCuelga > .001F) { java.util.Arrays.fill(b, 0); cuelga(b, t, d.paso * .3F + t * .09F * Math.abs(d.costado), d); mezclar(a, b, wCuelga); c.meta[0][3] *= d.cuerpo == CUELGA ? wCuelga : 0; c.meta[1][3] *= d.cuerpo == CUELGA ? wCuelga : 0; }
        if (wTrepa > .001F) { java.util.Arrays.fill(b, 0); float g = entre((d.bordeY + 9.5F) / 33, 0, 1); progreso = d.cuerpo == TREPA ? g : progreso; float viejo = c.meta[0][3]; trepa(b, progreso, d); mezclar(a, b, wTrepa); if (d.cuerpo == TREPA) { c.meta[0][3] *= Math.max(wTrepa, wCuelga); c.meta[1][3] *= Math.max(wTrepa, wCuelga); } else c.meta[0][3] = c.meta[1][3] = viejo; }
        c.meta[2][3] *= 1 - Math.max(col, wPlanea); c.meta[3][3] *= 1 - Math.max(col, wPlanea);
        if (d.estatico) { }
        float mu = (kr == null ? 0 : muneca(cual, kr[5]) * wr); if (kg != null) mu = mezcla(mu, muneca(accion, kg[5]), wg); s.munD = mu * (z ? 0 : 1); s.munI = mu * (z ? 1 : 0);
        c.armar(s); s.brazoD = s.brazoI = 1; s.peso = 1; float n = sen(t * .5F); s.sueltas[Pose.PIERNA_D] = (12 + 10 * n) * G * entre(d.nada * 2, 0, 1); s.sueltas[Pose.PIERNA_I] = (12 - 10 * n) * G * entre(d.nada * 2, 0, 1); s.sueltas[Pose.BRAZO_D] = s.sueltas[Pose.BRAZO_I] = -14 * G * entre(d.nada * 2, 0, 1);
        manos.calcular(this, d, dt, cual, wr, accion, kg == null ? 0 : wg, esp);
    }
    boolean otra() { return otraMano; } float fase() { return fase; } float mov() { return suave(wMov * 1.7F) * (1 - wAire); } float correr() { return wCorre; } float agache() { return wAg; } float golpazo() { return impacto; } float enAire() { return wAire; } float sacudon() { return rec; } int que() { return accion; } int rompe() { return cual; } float faseR() { return faseRomper - (float) Math.floor(faseRomper); } float momento() { return antes - inicio; } float cuelgue() { return wCuelga; } float trepada() { return wTrepa; } float enPared() { return wPared; } float ladeo() { return incZ; }
}
