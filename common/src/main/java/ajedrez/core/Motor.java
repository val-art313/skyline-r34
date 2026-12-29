package ajedrez.core;

import java.util.Random;

import static ajedrez.core.Posicion.*;

/** Como piensa Pelusa: mira jugadas y respuestas (busqueda alfa-beta) y le pone puntos a cada posicion. */
public final class Motor {
    public static final int FACIL = 0, NORMAL = 1, DIFICIL = 2, MATE = 30000;
    private static final int INF = 32000, TAM = 1 << 18;
    private static final int[] VALOR = {0, 100, 325, 335, 500, 975, 0}, VALOR_FIN = {0, 125, 300, 325, 530, 960, 0}, FASE = {0, 0, 1, 1, 2, 4, 0};
    private static final int[][] MEDIO = new int[7][64], FINAL = new int[7][64];
    static { // cuanto vale cada casilla para cada pieza, vista desde las blancas
        for (int s = 0; s < 64; s++) {
            int x = s & 7, y = s >> 3; double cx = 3.5 - Math.abs(x - 3.5), cy = 3.5 - Math.abs(y - 3.5), centro = Math.min(cx, cy) + .3 * (cx + cy);
            MEDIO[PEON][s] = y == 0 || y == 7 ? 0 : new int[]{0, 0, 2, 8, 16, 34, 60}[y] + (x == 3 || x == 4 ? new int[]{0, -14, 6, 22, 24, 20, 10}[y] : x == 2 || x == 5 ? (y == 3 ? 8 : y == 2 ? -2 : 0) : x == 0 || x == 7 ? -4 : 0); FINAL[PEON][s] = y == 0 || y == 7 ? 0 : new int[]{0, 0, 6, 16, 34, 66, 110}[y];
            MEDIO[CABALLO][s] = (int) (centro * 13 - 38) + (y == 0 ? -8 : 0) + (y >= 3 && y <= 5 ? 6 : 0); FINAL[CABALLO][s] = (int) (centro * 9 - 26);
            MEDIO[ALFIL][s] = (int) (centro * 6 - 14) + (y == 0 ? -10 : 0) + (y == 1 && (x == 1 || x == 6) ? 14 : 0); FINAL[ALFIL][s] = (int) (centro * 5 - 12);
            MEDIO[TORRE][s] = (y == 6 ? 18 : y == 0 ? (x == 3 || x == 4 ? 8 : x == 5 || x == 2 ? 5 : 0) : -3); FINAL[TORRE][s] = y == 6 ? 14 : 3;
            MEDIO[DAMA][s] = (int) (centro * 2) - (y == 0 ? 2 : 0) - (y >= 2 && y <= 4 ? 2 : 0); FINAL[DAMA][s] = (int) (centro * 7 - 10);
            MEDIO[REY][s] = y == 0 ? new int[]{18, 28, 10, -8, 0, -6, 32, 22}[x] : -16 - 16 * y; FINAL[REY][s] = (int) (centro * 13 - 34);
        }
    }
    private static final int[] AVANCE = {0, 4, 8, 18, 38, 70, 115, 0};

    private final Random azar; private final long[] tk = new long[TAM]; private final long[] tv = new long[TAM]; private final int[][] mov = new int[96][256], pts = new int[96][256]; private final long[][] deshago = new long[96][2]; private final int[][] mata = new int[96][2]; private final int[][] hist = new int[16][64]; private final long[] camino = new long[1024]; private int largo;
    private Posicion p; private long limite; private volatile boolean basta; private int nodos; public int profundidad, puntos; private static final class Corte extends RuntimeException { Corte() { super(null, null, false, false); } } private static final Corte CORTE = new Corte();
    public Motor(long semilla) { azar = new Random(semilla); }
    /** Deja de pensar enseguida. */ public void cortar() { basta = true; }
    public int nodos() { return nodos; }

    /** Elige una jugada. Devuelve 0 si no hay ninguna. */
    public int pensar(Partida g, int nivel) { return pensar(g, nivel, nivel == DIFICIL ? 2500 : 4000); }
    public int pensar(Partida g, int nivel, int ms) {
        int[] l = g.legales(); if (l.length == 0) return 0; preparar(g, ms); int[] v = new int[l.length];
        if (nivel == DIFICIL) { int j = fuerte(l); if (g.jugadas.size() < 6 && Math.abs(puntos) < 60) { p = new Posicion(g.pos); ventanas(l, v, 5, 20); int k = elegir(l, v, 12); if (k != 0) return k; } return j; }
        // Facil y normal miran todas las jugadas a poca profundidad y despues se equivocan un poco a proposito
        int prof = nivel == FACIL ? 1 : 2; ventanas(l, v, prof, INF); int mejor = -INF; for (int x : v) mejor = Math.max(mejor, x); puntos = mejor;
        if (nivel == FACIL) { if (azar.nextInt(100) < 62) return alguna(l, v, mejor, 700); return ruido(l, v, mejor, 130); }
        return azar.nextInt(100) < 20 && mejor < MATE - 100 ? alguna(l, v, mejor, 330) : ruido(l, v, mejor, 40);
    }
    /** Cualquiera que no pierda mucho mas que la mejor. */ private int alguna(int[] l, int[] v, int mejor, int margen) { int n = 0; int[] c = new int[l.length]; for (int i = 0; i < l.length; i++) if (v[i] > Math.min(mejor, 2000) - margen) c[n++] = l[i]; return n == 0 ? ruido(l, v, mejor, 40) : c[azar.nextInt(n)]; }
    /** Una buena jugada para recomendar. */ public int consejo(Partida g) { int[] l = g.legales(); if (l.length == 0) return 0; preparar(g, 700); return fuerte(l); }
    private int ruido(int[] l, int[] v, int mejor, int cuanto) { if (mejor > MATE - 100) { for (int i = 0; i < l.length; i++) if (v[i] == mejor) return l[i]; } int e = 0; double t = -1e9; for (int i = 0; i < l.length; i++) { double x = v[i] + azar.nextGaussian() * cuanto; if (v[i] < -MATE + 100) x = v[i]; if (x > t) { t = x; e = l[i]; } } return e; }
    /** En la apertura, varia entre las jugadas casi igual de buenas. */
    private int elegir(int[] l, int[] v, int margen) { int m = -INF; for (int x : v) m = Math.max(m, x); int n = 0; int[] c = new int[l.length]; for (int i = 0; i < l.length; i++) if (v[i] >= m - margen) c[n++] = l[i]; return n == 0 ? 0 : c[azar.nextInt(n)]; }
    /** Puntos de la posicion para el que juega; para decidir si acepta tablas. */
    public int evaluar(Partida g, int ms) { if (g.legales().length == 0) return 0; preparar(g, ms); fuerte(g.legales()); return puntos; }

    private void preparar(Partida g, int ms) { p = new Posicion(g.pos); basta = false; nodos = 0; puntos = 0; profundidad = 0; limite = System.nanoTime() + ms * 1000000L; for (int[] h : hist) java.util.Arrays.fill(h, 0); for (int[] k : mata) k[0] = k[1] = 0; long[] c = g.claves(); largo = Math.min(c.length, 800); System.arraycopy(c, 0, camino, 0, largo); }
    private void ventanas(int[] l, int[] v, int prof, int abre) {
        long[] d = new long[2]; int mejor = -INF; java.util.Arrays.fill(v, -INF); long antes = limite; limite = Math.max(limite, System.nanoTime() + 1500000000L);
        try { for (int i = 0; i < l.length; i++) { p.hacer(l[i], d); v[i] = tablas(1) ? 0 : -buscar(prof, -INF, abre >= INF ? INF : -(mejor - abre), 1, true); p.deshacer(l[i], d); mejor = Math.max(mejor, v[i]); } } catch (Corte e) { } limite = antes;
    }
    private int fuerte(int[] l) {
        int[] o = l.clone(); int mejor = o[0]; long[] d = new long[2]; int previo = 0;
        for (int prof = 1; prof <= 40; prof++) {
            int a = prof < 5 ? -INF : previo - 35, b = prof < 5 ? INF : previo + 35;
            try {
                while (true) {
                    int al = a, mx = -INF, mj = 0; for (int i = 0; i < o.length; i++) {
                        p.hacer(o[i], d); int v; if (tablas(1)) v = 0; else if (i == 0) v = -buscar(prof - 1, -b, -al, 1, true); else { v = -buscar(prof - 1, -al - 1, -al, 1, true); if (v > al && v < b) v = -buscar(prof - 1, -b, -al, 1, true); } p.deshacer(o[i], d);
                        if (v > mx) { mx = v; mj = o[i]; if (v > a) { mejor = mj; for (int k = i; k > 0; k--) o[k] = o[k - 1]; o[0] = mj; } } al = Math.max(al, v); if (al >= b) break;
                    }
                    if (mx <= a && a > -INF) { a = -INF; continue; } if (mx >= b && b < INF) { b = INF; continue; } previo = puntos = mx; profundidad = prof; break;
                }
            } catch (Corte e) { return mejor; }
            if (Math.abs(puntos) > MATE - 100 && prof > MATE - Math.abs(puntos) || o.length == 1 && prof >= 6) break;
        } return mejor;
    }
    private boolean tablas(int capa) { if (p.reloj >= 100 || p.sinMaterial()) return true; long k = p.clave(); for (int i = largo - 1; i >= 0; i--) if (camino[i] == k) return true; return false; }

    private int buscar(int prof, int a, int b, int capa, boolean nulo) {
        if ((++nodos & 1023) == 0 && (basta || System.nanoTime() > limite)) throw CORTE; if (capa >= 90) return puntuar(p);
        boolean jaque = p.jaque(); if (jaque) prof++; if (prof <= 0) return calma(a, b, capa);
        a = Math.max(a, -MATE + capa); b = Math.min(b, MATE - capa - 1); if (a >= b) return a; boolean pv = b - a > 1; long k = p.clave(); int h = (int) (k & TAM - 1), jt = 0;
        if (tk[h] == k) { long e = tv[h]; jt = (int) (e & 0x3FFFF); int v = (short) (e >> 32), pr = (int) (e >> 48 & 255), c = (int) (e >> 56 & 3); if (v > MATE - 100) v -= capa; else if (v < -MATE + 100) v += capa; if (pr >= prof && !pv && (c == 0 || c == 1 && v >= b || c == 2 && v <= a)) return v; }
        long[] d = deshago[capa]; int est = jaque ? 0 : puntuar(p);
        if (!pv && !jaque && Math.abs(b) < MATE - 100) {
            if (prof <= 3 && est - 110 * prof >= b) return est;
            if (nulo && prof >= 3 && est >= b && piezas()) { p.pasar(d); int v = -buscar(prof - 3 - prof / 5, -b, -b + 1, capa + 1, false); p.volver(d); if (v >= b) return v > MATE - 100 ? b : v; }
        }
        int[] m = mov[capa], s = pts[capa]; int n = p.seudo(m, false), hechas = 0, mejor = -INF, mj = 0, a0 = a; ordenar(m, s, n, jt, capa); camino[largo++] = k;
        try {
            for (int i = 0; i < n; i++) {
                int j = tomar(m, s, n, i); boolean come = p.t[j >> 6 & 63] != 0 || corona(j) != 0 || marca(j) == AL_PASO; int q = p.t[j & 63];
                if (!pv && !jaque && !come && hechas > 0 && prof <= 2 && est + 120 * prof < a && mejor > -MATE + 100) continue;
                p.hacer(j, d); if (p.atacada(p.rey[p.turnoNegro ? 0 : 1], p.turnoNegro)) { p.deshacer(j, d); continue; } hechas++; int v;
                if (tablas(capa)) v = 0; else if (hechas == 1) v = -buscar(prof - 1, -b, -a, capa + 1, true); else {
                    int menos = prof >= 3 && hechas > 3 && !come && !jaque ? 1 + (hechas > 10 ? 1 : 0) + (prof > 6 && hechas > 6 ? 1 : 0) : 0; if (menos > 0 && (j == mata[capa][0] || j == mata[capa][1])) menos--; if (pv && menos > 0) menos--;
                    v = -buscar(prof - 1 - menos, -a - 1, -a, capa + 1, true); if (v > a && menos > 0) v = -buscar(prof - 1, -a - 1, -a, capa + 1, true); if (v > a && v < b) v = -buscar(prof - 1, -b, -a, capa + 1, true); }
                p.deshacer(j, d); if (v > mejor) { mejor = v; mj = j; } if (v > a) { a = v; if (a >= b) { if (!come) { if (mata[capa][0] != j) { mata[capa][1] = mata[capa][0]; mata[capa][0] = j; } int[] z = hist[q]; z[j >> 6 & 63] = Math.min(9000, z[j >> 6 & 63] + prof * prof); } break; } }
            }
        } finally { largo--; }
        if (hechas == 0) return jaque ? -MATE + capa : 0; int g = mejor > MATE - 100 ? mejor + capa : mejor < -MATE + 100 ? mejor - capa : mejor; tk[h] = k; tv[h] = mj & 0x3FFFFL | (long) (g & 0xFFFF) << 32 | (long) Math.min(255, Math.max(0, prof)) << 48 | (long) (mejor >= b ? 1 : mejor <= a0 ? 2 : 0) << 56; return mejor;
    }
    private boolean piezas() { int c = p.turnoNegro ? 8 : 0; for (int q : p.t) if (q != 0 && (q & 8) == c && (q & 7) != PEON && (q & 7) != REY) return true; return false; }
    /** Sigue las capturas hasta que la posicion queda tranquila. */
    private int calma(int a, int b, int capa) {
        if ((++nodos & 1023) == 0 && (basta || System.nanoTime() > limite)) throw CORTE; int est = puntuar(p); if (capa >= 90 || est >= b) return est; int mejor = est; if (est > a) a = est; int[] m = mov[capa], s = pts[capa]; int n = p.seudo(m, true); long[] d = deshago[capa]; ordenar(m, s, n, 0, capa);
        for (int i = 0; i < n; i++) { int j = tomar(m, s, n, i), c = p.t[j >> 6 & 63] & 7; if (est + VALOR[c] + (corona(j) != 0 ? 900 : 0) + 200 < a && marca(j) == 0) continue; if (corona(j) != 0 && corona(j) != DAMA) continue;
            p.hacer(j, d); if (p.atacada(p.rey[p.turnoNegro ? 0 : 1], p.turnoNegro)) { p.deshacer(j, d); continue; } int v = -calma(-b, -a, capa + 1); p.deshacer(j, d); if (v > mejor) { mejor = v; if (v > a) { a = v; if (a >= b) break; } } } return mejor;
    }
    private void ordenar(int[] m, int[] s, int n, int jt, int capa) { for (int i = 0; i < n; i++) { int j = m[i], c = p.t[j >> 6 & 63] & 7, q = p.t[j & 63]; s[i] = j == jt ? 1000000 : c != 0 ? 100000 + VALOR[c] * 10 - VALOR[q & 7] + corona(j) * 1000 : corona(j) == DAMA ? 95000 : marca(j) == AL_PASO ? 100900 : j == mata[capa][0] ? 90000 : j == mata[capa][1] ? 89000 : hist[q][j >> 6 & 63]; } }
    private static int tomar(int[] m, int[] s, int n, int i) { int k = i; for (int q = i + 1; q < n; q++) if (s[q] > s[k]) k = q; int j = m[k], v = s[k]; m[k] = m[i]; s[k] = s[i]; m[i] = j; s[i] = v; return j; }

    /** Puntos de una posicion para el que tiene el turno. */
    static int puntuar(Posicion p) {
        int me = 0, fi = 0, fase = 0; int[] t = p.t; int pb = 0, pn = 0, ab = 0, an = 0; int filasB = 0, filasN = 0; // 4 bits por columna: cuantos peones
        for (int s = 8; s < 56; s++) { if (t[s] == PEON) filasB += 1 << (s & 7) * 4; else if (t[s] == (PEON | 8)) filasN += 1 << (s & 7) * 4; }
        for (int s = 0; s < 64; s++) {
            int q = t[s]; if (q == 0) continue; int k = q & 7, x = s & 7; boolean n = q > 8; int v = n ? s ^ 56 : s, y = v >> 3; int a = VALOR[k] + MEDIO[k][v], b = VALOR_FIN[k] + FINAL[k][v]; fase += FASE[k]; int mias = n ? filasN : filasB, otras = n ? filasB : filasN;
            switch (k) {
                case PEON -> { if ((mias >>> x * 4 & 15) > 1) { a -= 9; b -= 16; } if ((x == 0 || (mias >>> (x - 1) * 4 & 15) == 0) && (x == 7 || (mias >>> (x + 1) * 4 & 15) == 0)) { a -= 11; b -= 13; } if (libre(t, s, n)) { a += AVANCE[y] / 2; b += AVANCE[y]; } }
                case ALFIL -> { if (n) an++; else ab++; int mv = alcance(t, s, 4, 8); a += mv * 4 - 22; b += mv * 4 - 22; }
                case CABALLO -> { int mv = 0; for (int o : SALTA[s]) if (t[o] == 0 || t[o] > 8 != n) mv++; a += mv * 4 - 15; b += mv * 3 - 11; }
                case TORRE -> { if ((mias >>> x * 4 & 15) == 0) { a += (otras >>> x * 4 & 15) == 0 ? 24 : 12; b += 8; } int mv = alcance(t, s, 0, 4); a += mv * 2 - 12; b += mv * 4 - 26; }
                case REY -> { int e = 0; if (y <= 1) for (int f = Math.max(0, x - 1); f <= Math.min(7, x + 1); f++) { int u = s + (f - x) + (n ? -8 : 8); if (u >= 0 && u < 64 && t[u] == (PEON | q & 8)) e += 11; else { int w = u + (n ? -8 : 8); if (w >= 0 && w < 64 && t[w] == (PEON | q & 8)) e += 6; else e -= (otras >>> f * 4 & 15) == 0 ? 20 : 10; } } a += e; }
                default -> { }
            }
            if (n) { me -= a; fi -= b; } else { me += a; fi += b; }
        }
        if (ab >= 2) { me += 28; fi += 45; } if (an >= 2) { me -= 28; fi -= 45; } if (fase > 24) fase = 24;
        if (fase <= 8 && Math.abs(fi) > 250) { boolean gn = fi < 0; int r = p.rey[gn ? 0 : 1], o = p.rey[gn ? 1 : 0]; int rx = r & 7, ry = r >> 3, borde = Math.max(3 - rx, rx - 4) + Math.max(3 - ry, ry - 4), lejos = Math.abs(rx - (o & 7)) + Math.abs(ry - (o >> 3)); int e = borde * 12 + (14 - lejos) * 6; fi += gn ? -e : e; } // arrinconar al rey solo
        int v = (me * fase + fi * (24 - fase)) / 24; return (p.turnoNegro ? -v : v) + 10;
    }
    private static final int[][] SALTA = new int[64][]; private static final int[] PX = {1, -1, 0, 0, 1, 1, -1, -1}, PY = {0, 0, 1, -1, 1, -1, 1, -1};
    static { for (int s = 0; s < 64; s++) { int[] a = new int[8]; int n = 0; for (int o = 0; o < 64; o++) { int x = (s & 7) - (o & 7), y = (s >> 3) - (o >> 3); if (x * x + y * y == 5) a[n++] = o; } SALTA[s] = java.util.Arrays.copyOf(a, n); } }
    private static int alcance(int[] t, int s, int a, int z) { int n = 0; for (int d = a; d < z; d++) { int x = (s & 7) + PX[d], y = (s >> 3) + PY[d]; while (x >= 0 && x < 8 && y >= 0 && y < 8) { n++; if (t[y * 8 + x] != 0) break; x += PX[d]; y += PY[d]; } } return n; }
    private static boolean libre(int[] t, int s, boolean n) { int x = s & 7, d = n ? -1 : 1, o = PEON | (n ? 0 : 8); for (int y = (s >> 3) + d; y > 0 && y < 7; y += d) for (int f = Math.max(0, x - 1); f <= Math.min(7, x + 1); f++) if (t[y * 8 + f] == o) return false; return true; }
}
