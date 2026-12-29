package clown.core;

import static clown.core.Curva.*;

/** Movimientos del Clown Rat. El modelo mide .741 de alto; con ESCALA queda de dos bloques. */
public final class Rata {
    private Rata() { }
    public static final float ESCALA = 2.7F, ALTO = 2; public static final int SALE = 58, ENTRA = 82, GOLPE = 12, PEGA = 6;
    /** Tamanio de su caja: mas chica que el cuerpo. */ public static final float CAJA = .32F, BORDE = 3 * CAJA * .98F, HUECO = 1.18F * CAJA;
    public static final String[] GRUPOS = {"cuerpo", "ojos", "cola", "gorro", "espada"};
    private static final int CAD = 1, TOR = 2, CAB = 3, OI = 4, OD = 5, GO = 6, GM = 7, GP = 8, GI1 = 9, GI2 = 10, GD1 = 11, GD2 = 12, BI = 13, CI = 14, MI = 15, BD = 16, CD = 17, MD = 18, PI = 19, RI = 20, FI = 21, PD = 22, RD = 23, FD = 24, C0 = 25, ESP = 31;

    /** Todo lo que cambia la figura en un cuadro. */
    public static final class Estado {
        /** Ticks de vida. */ public float edad; /** Golpe en marcha: cual (0 a 3) y cuanto lleva, o t menor que 0. */ public int golpe; public float t = -1;
        /** Cuanto se mueve hacia adelante y de costado (0 a 1), y donde mira. */ public float va, lado, mira, arriba;
        /** Cuanto lleva saliendo o metiendose en la caja, en ticks, o -1. */ public float sale = -1, entra = -1;
    }
    /** Lo que resulta: la pose, la altura de los pies y la forma en que la aprieta la caja. */
    public static final class Figura { public Modelo.Pose pose; public float y, caja, abre, tiembla, rota; public boolean hayCaja, seVe = true; public Modelo.Cambio aprieta; public Mat base; }

    public static Figura figura(Estado e) {
        Figura f = new Figura(); Modelo o = Modelo.de("rata"); Modelo.Pose p = o.new Pose(); f.pose = p; float ed = e.edad, res = seno(ed * .09F); float estira = 1, menea = 0, manos = 0, patalea = 0, giro = 0;
        if (e.sale >= 0) {
            float t = e.sale; f.hayCaja = true; f.caja = lin(t, 0, 16); f.abre = rebote(t, 21, 27); f.tiembla = tramo(t, 15, 17) * (1 - tramo(t, 20, 22)) + .35F * tramo(t, 28, 29) * (1 - tramo(t, 34, 36)); f.rota = lin(t, 40, 64); f.seVe = t > 21;
            // asoma la cabeza, se traba en la cintura, forcejea y sale de un salto
            f.y = ruta(t, 21, -1.25F, 26, -.02F, 28, -.16F, 31, .20F, 33, .10F, 35, .26F, 36, .16F, 41, 1.6F, 43, 1.7F, 49, 0); menea = tramo(t, 27, 29) * (1 - tramo(t, 35, 36)); manos = tramo(t, 25, 28) * (1 - tramo(t, 36, 38)); patalea = tramo(t, 36, 38) * (1 - tramo(t, 47, 50)); giro = -360 * tramo(t, 37, 48);
            estira = 1 + .22F * seno(lin(t, 35, 41) * Math.PI) - .26F * seno(lin(t, 48, 53) * Math.PI) + .1F * seno(lin(t, 53, 58) * Math.PI);
        } else if (e.entra >= 0) {
            float t = e.entra; f.hayCaja = true; f.caja = lin(t, 1, 14); f.abre = rebote(t, 9, 14) * (1 - rebote(t, 56, 60)); f.rota = lin(t, 66, ENTRA); f.seVe = t < 57;
            // salta, cae, se traba en la cintura, empuja, se traba en la cabeza y al final entra
            f.y = ruta(t, 0, 0, 3, -.05F, 9, 1.55F, 13, 1.65F, 18, .30F, 20, .42F, 25, .24F, 28, .32F, 33, -.10F, 35, -.02F, 41, -.26F, 44, -.18F, 49, -.44F, 51, -.28F, 56, -1.25F);
            menea = tramo(t, 18, 20) * (1 - tramo(t, 52, 54)); manos = tramo(t, 24, 28) * (1 - tramo(t, 51, 55)); patalea = tramo(t, 3, 6) * (1 - tramo(t, 24, 28)); estira = 1 + .2F * seno(lin(t, 3, 11) * Math.PI) - .12F * seno(lin(t, 18, 21) * Math.PI) - .1F * (seno(lin(t, 28, 33) * Math.PI) + seno(lin(t, 44, 49) * Math.PI)) + .18F * seno(lin(t, 50, 56) * Math.PI);
            f.tiembla = .4F * menea + tramo(t, 58, 60) * (1 - .3F * tramo(t, 64, 66)); 
        }
        boolean trabada = manos > 0; float flota = f.hayCaja ? 0 : 1;
        // ---- en reposo flota al lado del jugador: respira, mueve la cola, las orejas y los cuernos del gorro
        p.t(1, 0, res * .008F * flota, 0); p.g(CAD, 4 * flota + 16 * e.va, 0, -8 * e.lado); p.g(TOR, 2 + res * 1.6F + 6 * e.va, 0, 0); p.g(CAB, e.arriba * .7F - 6 - 14 * e.va + res * 1.5F, e.mira * .8F, seno(ed * .045F) * 4);
        p.g(OI, 0, 0, seno(ed * .13F) * 3 + tic(ed, 0) * 16); p.g(OD, 0, 0, -seno(ed * .13F + 1) * 3 - tic(ed, 31) * 16); p.g(GM, -4 + seno(ed * .08F) * 4 - 14 * e.va, 0, seno(ed * .06F) * 5); p.g(GP, seno(ed * .08F - .8F) * 7 - 12 * e.va, 0, seno(ed * .06F - .8F) * 8);
        p.g(GI1, 4 * res - 12 * e.va, 0, seno(ed * .1F) * 4); p.g(GI2, 6 * seno(ed * .09F - .7F) - 14 * e.va, 0, seno(ed * .1F - .7F) * 9); p.g(GD1, 4 * res - 12 * e.va, 0, -seno(ed * .1F + .5F) * 4); p.g(GD2, 6 * seno(ed * .09F - .7F) - 14 * e.va, 0, -seno(ed * .1F - .2F) * 9);
        for (int k = 0; k < 6; k++) p.g(C0 + k, (k < 3 ? 16 : -20) + seno(ed * .12F - k * .7F) * 6, seno(ed * .1F - k * .75F) * (9 + k * 1.5F), 0);
        // brazo de la espada adelante y arriba; el otro en la cadera
        p.g(BI, 0, -34, -28 + res * 2); p.g(CI, 0, -30, 22); p.g(MI, 0, 34, 0); p.g(ESP, -62 + seno(ed * .09F + .5F) * 5, 6, 0); p.g(BD, 0, -20, 46 - res * 2); p.g(CD, 0, 52, 4); p.g(MD, 0, 0, 0);
        float pf = flota * (1 - e.va * .3F); p.g(PI, 12 * pf + 30 * e.va + res * 2, 0, 4); p.g(RI, 16 * pf + 26 * e.va + seno(ed * .09F - .6F) * 4, 0, 0); p.g(FI, 26 * pf, 0, 0); p.g(PD, -24 * pf + 34 * e.va - res * 2, 0, -4); p.g(RD, 46 * pf + 14 * e.va + seno(ed * .09F) * 4, 0, 0); p.g(FD, 28 * pf, 0, 0);
        if (e.t >= 0 && !f.hayCaja) golpe(p, e.golpe, e.t);
        if (manos > 0) { // apoya las dos manos en el borde y hace fuerza
            float fz = seno(ed * 1.1F) * menea; quita(p, BI, manos); quita(p, CI, manos); quita(p, MI, manos); quita(p, BD, manos); quita(p, CD, manos); quita(p, MD, manos); p.g(BI, 0, -10 * manos, (-30 + fz * 8) * manos); p.g(CI, 0, 0, -34 * manos); p.g(BD, 0, 10 * manos, (30 + fz * 8) * manos); p.g(CD, 0, 0, 34 * manos);
        }
        if (menea > 0) { float w = seno(ed * .95F) * menea; p.g(CAD, 0, w * 13, w * 5); p.g(TOR, seno(ed * .7F) * 6 * menea, -w * 9, -w * 9); p.g(CAB, -10 * menea + seno(ed * 1.3F) * 7 * menea, w * 16, w * 10); p.g(OI, 0, 0, w * 14); p.g(OD, 0, 0, w * 14); p.g(GM, 0, 0, -w * 18); p.g(GP, 0, 0, -w * 26); p.g(GI2, 0, 0, w * 22); p.g(GD2, 0, 0, w * 22); }
        if (patalea > 0) { float w = seno(ed * 1.05F) * patalea; p.g(PI, w * 38 - 12 * patalea, 0, 0); p.g(PD, -w * 38 - 12 * patalea, 0, 0); p.g(RI, 20 * patalea + w * 18, 0, 0); p.g(RD, 20 * patalea - w * 18, 0, 0); p.g(BI, 0, 0, 40 * patalea + w * 14); p.g(BD, 0, 0, -60 * patalea + w * 14); }
        f.base = new Mat().mueve(0, f.y, 0).gy(giro).escala(ESCALA * (float) Math.sqrt(1 / estira), ESCALA * estira, ESCALA * (float) Math.sqrt(1 / estira)); p.lista(f.base);
        if (f.hayCaja && f.rota <= .02F) f.aprieta = aprieta(menea);
        return f;
    }
    private static float tic(float ed, int d) { float q = (ed + d) % 74; return q < 6 ? seno(q / 6 * Math.PI) : 0; }
    private static void quita(Modelo.Pose p, int h, float t) { for (int k = 0; k < 3; k++) p.r[h * 3 + k] *= 1 - t; }

    /** Lo que esta adentro de la caja se achica para entrar por el hueco; lo que queda afuera se infla un poco al hacer fuerza. */
    private static Modelo.Cambio aprieta(float fuerza) {
        final float piso = .05F, prof = BORDE - piso - .06F;
        return (q, i) -> {
            float y = q[i + 1], d = BORDE - y, w = 1 - suave((y - BORDE + .10F) / .42F); if (d > 0) q[i + 1] = BORDE - prof * (1 - (float) Math.exp(-d / prof)); if (w <= 0) return;
            float x = q[i], z = q[i + 2], r = HUECO, nx = r * (float) Math.tanh(x / r), nz = r * (float) Math.tanh(z / r); q[i] = x + (nx - x) * w; q[i + 2] = z + (nz - z) * w; float b = 1 + .16F * fuerza * (float) Math.exp(-Math.pow((y - BORDE - .30F) / .2F, 2)); q[i] *= b; q[i + 2] *= b;
        };
    }
    /** Golpes con la espada de juguete: revez, hachazo, estocada y trompo. */
    private static void golpe(Modelo.Pose p, int c, float t) {
        float v = 1 - tramo(t, 9, GOLPE), a = tramo(t, 0, 3.6F), g = tramo(t, 3.6F, 7F), k = tramo(t, 0, 1.5F) * v; for (int h : new int[]{BI, CI, MI, ESP}) quita(p, h, k);
        switch (c) {
            case 0 -> { p.g(TOR, 8 * g * v, (52 * a - 112 * g) * v, 0); p.g(CAD, 0, (18 * a - 36 * g) * v, 0); p.g(CAB, 0, (-34 * a + 74 * g) * v, 0); p.g(BI, 0, (18 * a - 104 * g) * k, 8 * k); p.g(CI, 0, (-14 + 14 * g) * k, 0); p.g(ESP, 0, (78 * a - 60 * g) * k, 78 * k); p.g(BD, 0, 30 * k, -20 * k); }
            case 1 -> { p.g(TOR, (-20 * a + 52 * g) * v, -10 * a * v, 0); p.g(CAB, (14 * a - 34 * g) * v, 0, 0); p.g(BI, 0, (-46 * a - 38 * g) * k, (72 * a - 112 * g) * k); p.g(CI, 0, -20 * k, (24 * a - 24 * g) * k); p.g(ESP, (-150 * a + 158 * g) * k, 0, 0); p.g(PD, -30 * g * v, 0, 0); p.g(PI, 24 * g * v, 0, 0); p.t(CAD, 0, .05F * a * (1 - g), 0); p.g(BD, 0, 0, -40 * a * v); }
            case 2 -> { p.g(TOR, 14 * g * v, (44 * a - 78 * g) * v, 0); p.g(CAB, 0, (-34 * a + 60 * g) * v, 0); p.g(CAD, 14 * g * v, 0, 0); p.g(BI, 0, (24 * a - 96 * g) * k, 4 * k); p.g(CI, 0, (-70 * a + 65 * g) * k, 0); p.g(MI, 0, (40 * a - 12 * g) * k, 0); p.g(ESP, -30 * g * k, (40 * a + 32 * g) * k, 0); p.t(CAD, 0, 0, (-.05F * a + .17F * g) * v); p.g(PD, 46 * g * v, 0, 0); p.g(PI, -26 * g * v, 0, 0); }
            default -> { p.g(0, 0, -360 * tramo(t, 1.5F, 10), 0); p.g(BI, 0, 0, 10 * k); p.g(ESP, 0, 84 * k, 84 * k); p.g(BD, 0, 0, -8 * k); p.g(PI, 0, 0, 22 * k); p.g(PD, 0, 0, -22 * k); p.t(0, 0, .05F * seno(lin(t, 0, 11) * Math.PI), 0); }
        }
    }
    /** Solo el sombrero con su ojo, en modo espectador. */
    public static Modelo.Pose sombrero(float ed, float vel) {
        Modelo o = Modelo.de("rata"); Modelo.Pose p = o.new Pose(); p.g(GM, seno(ed * .1F) * 5 - 26 * vel, 0, seno(ed * .07F) * 6); p.g(GP, seno(ed * .1F - .8F) * 9 - 24 * vel, 0, seno(ed * .07F - .8F) * 10);
        p.g(GI1, seno(ed * .12F) * 4 - 22 * vel, 0, seno(ed * .12F) * 8 + 16 * vel); p.g(GI2, seno(ed * .12F - .7F) * 8 - 22 * vel, 0, seno(ed * .12F - .7F) * 14); p.g(GD1, seno(ed * .12F) * 4 - 22 * vel, 0, -seno(ed * .12F) * 8 - 16 * vel); p.g(GD2, seno(ed * .12F - .7F) * 8 - 22 * vel, 0, -seno(ed * .12F - .7F) * 14);
        return p.lista(new Mat().escala(ESCALA, ESCALA, ESCALA).mueve(0, -.4825F, .04F));
    }
    /** Espadas de luz de la caja que atrapa. mete: 0 afuera apuntando, 1 clavada hasta la guarda. */
    public static final int ESPADAS = 12;
    public static Mat clavada(int k, float mete, float ancho, float alto) {
        Mat m = new Mat(); float a = azar(k * 5 + 3), b = azar(k * 5 + 4), l; if (k >= 9) { l = Math.max(alto * 1.18F, .9F); return m.mueve((k - 10) * ancho * .27F, alto + .02F, (a - .5F) * ancho * .5F).gy(b * 90).gx(90 + (a - .5F) * 14).mueve(0, 0, -l * 1.12F * (1 - mete)).escala(l, l, l); }
        l = Math.max(ancho * 1.35F, .9F); return m.mueve(0, alto * (.20F + .29F * (k / 4) + .07F * a), 0).gy(k * 90 + 34 * (k / 4) + (b - .5F) * 26).gx((a - .5F) * 30).mueve((b - .5F) * ancho * .4F, 0, -ancho * .58F - l * 1.12F * (1 - mete)).escala(l, l, l);
    }
}
