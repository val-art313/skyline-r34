package ajedrez.core;

import java.util.Random;

/**
 * Una posicion de ajedrez con las reglas de como se mueve cada pieza.
 * Casillas: 0 = a1, 7 = h1, 63 = h8. Piezas: 1..6 = peon, caballo, alfil, torre, dama, rey; las negras suman 8.
 * Jugada: desde | hasta << 6 | corona << 12 | marca << 16.
 */
public final class Posicion {
    public static final int PEON = 1, CABALLO = 2, ALFIL = 3, TORRE = 4, DAMA = 5, REY = 6, NEGRA = 8;
    public static final int AL_PASO = 1 << 16, ENROQUE = 2 << 16, DOBLE = 3 << 16;
    /** Permisos de enroque: 1 = blanco corto, 2 = blanco largo, 4 = negro corto, 8 = negro largo. */
    public final int[] t = new int[64]; public final int[] rey = new int[2];
    public boolean turnoNegro; public int enroques, alPaso = -1, reloj, numero = 1; long clave;

    private static final int[][] SALTOS = new int[64][], PASOS = new int[64][]; private static final int[][][] RAYOS = new int[64][8][];
    private static final int[] DX = {1, -1, 0, 0, 1, 1, -1, -1}, DY = {0, 0, 1, -1, 1, -1, 1, -1};
    private static final long[][] Z = new long[16][64]; private static final long[] ZE = new long[16], ZP = new long[8]; private static final long ZT; private static final int[] QUITA = new int[64];
    static {
        for (int s = 0; s < 64; s++) {
            int x = s & 7, y = s >> 3, n = 0; int[] a = new int[8]; for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++) if (dx * dx + dy * dy == 5 && en(x + dx, y + dy)) a[n++] = (y + dy) * 8 + x + dx; SALTOS[s] = java.util.Arrays.copyOf(a, n);
            n = 0; for (int d = 0; d < 8; d++) { if (en(x + DX[d], y + DY[d])) a[n++] = s + DY[d] * 8 + DX[d]; int[] r = new int[7]; int m = 0; for (int k = 1; en(x + DX[d] * k, y + DY[d] * k); k++) r[m++] = s + (DY[d] * 8 + DX[d]) * k; RAYOS[s][d] = java.util.Arrays.copyOf(r, m); } PASOS[s] = java.util.Arrays.copyOf(a, n); QUITA[s] = 15;
        }
        QUITA[0] = 13; QUITA[7] = 14; QUITA[4] = 12; QUITA[56] = 7; QUITA[63] = 11; QUITA[60] = 3;
        Random r = new Random(20261229); for (long[] a : Z) for (int k = 0; k < 64; k++) a[k] = r.nextLong(); for (int k = 0; k < 16; k++) ZE[k] = r.nextLong(); for (int k = 0; k < 8; k++) ZP[k] = r.nextLong(); ZT = r.nextLong();
    }
    private static boolean en(int x, int y) { return x >= 0 && x < 8 && y >= 0 && y < 8; }
    public static int desde(int j) { return j & 63; } public static int hasta(int j) { return j >> 6 & 63; } public static int corona(int j) { return j >> 12 & 7; } public static int marca(int j) { return j & 3 << 16; }

    public Posicion() { this("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"); }
    public Posicion(String fen) {
        String[] p = fen.trim().split("\\s+"); int x = 0, y = 7;
        for (char c : p[0].toCharArray()) { if (c == '/') { x = 0; y--; } else if (c <= '9') x += c - '0'; else { int q = "PNBRQK".indexOf(Character.toUpperCase(c)) + 1; if (Character.isLowerCase(c)) q |= NEGRA; t[y * 8 + x] = q; if ((q & 7) == REY) rey[q >> 3] = y * 8 + x; x++; } }
        turnoNegro = p.length > 1 && p[1].equals("b"); if (p.length > 2) for (char c : p[2].toCharArray()) { int k = "KQkq".indexOf(c); if (k >= 0) enroques |= 1 << k; }
        if (p.length > 3 && !p[3].equals("-")) alPaso = casilla(p[3]); if (p.length > 4) reloj = Integer.parseInt(p[4]); if (p.length > 5) numero = Integer.parseInt(p[5]); clave = calcular();
    }
    public Posicion(Posicion o) { System.arraycopy(o.t, 0, t, 0, 64); rey[0] = o.rey[0]; rey[1] = o.rey[1]; turnoNegro = o.turnoNegro; enroques = o.enroques; alPaso = o.alPaso; reloj = o.reloj; numero = o.numero; clave = o.clave; }
    public String fen() {
        StringBuilder b = new StringBuilder(); for (int y = 7; y >= 0; y--) { int v = 0; for (int x = 0; x < 8; x++) { int q = t[y * 8 + x]; if (q == 0) { v++; continue; } if (v > 0) b.append(v); v = 0; char c = "?PNBRQK".charAt(q & 7); b.append(q >= NEGRA ? Character.toLowerCase(c) : c); } if (v > 0) b.append(v); if (y > 0) b.append('/'); }
        b.append(turnoNegro ? " b " : " w "); if (enroques == 0) b.append('-'); else for (int k = 0; k < 4; k++) if ((enroques >> k & 1) != 0) b.append("KQkq".charAt(k)); return b.append(' ').append(alPaso < 0 ? "-" : nombre(alPaso)).append(' ').append(reloj).append(' ').append(numero).toString();
    }
    public static String nombre(int s) { return "" + (char) ('a' + (s & 7)) + (char) ('1' + (s >> 3)); }
    public static int casilla(String s) { return s.charAt(0) - 'a' + (s.charAt(1) - '1') * 8; }
    private long calcular() { long c = ZE[enroques]; for (int s = 0; s < 64; s++) if (t[s] != 0) c ^= Z[t[s]][s]; if (alPaso >= 0) c ^= ZP[alPaso & 7]; return turnoNegro ? c ^ ZT : c; }
    public long clave() { return clave; }
    /** Para contar repeticiones: la captura al paso solo cuenta si de verdad se puede hacer. */
    public long claveRepeticion() { if (alPaso < 0) return clave; int[] m = new int[256]; int n = legales(m); for (int k = 0; k < n; k++) if (marca(m[k]) == AL_PASO) return clave; return clave ^ ZP[alPaso & 7]; }

    public boolean atacada(int s, boolean porNegras) {
        int c = porNegras ? NEGRA : 0, x = s & 7, y = s >> 3, py = porNegras ? y + 1 : y - 1;
        if (py >= 0 && py < 8) { if (x > 0 && t[py * 8 + x - 1] == (PEON | c)) return true; if (x < 7 && t[py * 8 + x + 1] == (PEON | c)) return true; }
        for (int o : SALTOS[s]) if (t[o] == (CABALLO | c)) return true; for (int o : PASOS[s]) if (t[o] == (REY | c)) return true;
        for (int d = 0; d < 8; d++) for (int o : RAYOS[s][d]) { int q = t[o]; if (q == 0) continue; if (q == (DAMA | c) || q == ((d < 4 ? TORRE : ALFIL) | c)) return true; break; } return false;
    }
    public boolean jaque() { return atacada(rey[turnoNegro ? 1 : 0], !turnoNegro); }

    /** Jugadas que cumplen el movimiento de cada pieza, sin mirar todavia si el rey propio queda en jaque. */
    int seudo(int[] m, boolean soloCapturas) {
        int n = 0, c = turnoNegro ? NEGRA : 0;
        for (int s = 0; s < 64; s++) {
            int q = t[s]; if (q == 0 || (q & 8) != c) continue;
            switch (q & 7) {
                case PEON -> {
                    int x = s & 7, y = s >> 3, d = turnoNegro ? -8 : 8, u = s + d, fin = turnoNegro ? 0 : 7;
                    if (t[u] == 0) { if (u >> 3 == fin) n = corona(m, n, s, u); else if (!soloCapturas) { m[n++] = s | u << 6; if (y == (turnoNegro ? 6 : 1) && t[u + d] == 0) m[n++] = s | u + d << 6 | DOBLE; } }
                    for (int e = -1; e <= 1; e += 2) { if (x + e < 0 || x + e > 7) continue; int o = u + e, b = t[o]; if (b != 0 && (b & 8) != c) { if (o >> 3 == fin) n = corona(m, n, s, o); else m[n++] = s | o << 6; } else if (o == alPaso && b == 0 && t[o - d] == (PEON | c ^ 8)) m[n++] = s | o << 6 | AL_PASO; }
                }
                case CABALLO -> { for (int o : SALTOS[s]) if (t[o] == 0 ? !soloCapturas : (t[o] & 8) != c) m[n++] = s | o << 6; }
                case REY -> {
                    for (int o : PASOS[s]) if (t[o] == 0 ? !soloCapturas : (t[o] & 8) != c) m[n++] = s | o << 6;
                    int b = turnoNegro ? 56 : 0, p = enroques >> (turnoNegro ? 2 : 0); if (!soloCapturas && s == b + 4 && (p & 3) != 0 && !atacada(s, !turnoNegro)) {
                        if ((p & 1) != 0 && t[b + 5] == 0 && t[b + 6] == 0 && t[b + 7] == (TORRE | c) && !atacada(b + 5, !turnoNegro) && !atacada(b + 6, !turnoNegro)) m[n++] = s | b + 6 << 6 | ENROQUE;
                        if ((p & 2) != 0 && t[b + 3] == 0 && t[b + 2] == 0 && t[b + 1] == 0 && t[b] == (TORRE | c) && !atacada(b + 3, !turnoNegro) && !atacada(b + 2, !turnoNegro)) m[n++] = s | b + 2 << 6 | ENROQUE; }
                }
                default -> { int k = q & 7, a = k == ALFIL ? 4 : 0, z = k == TORRE ? 4 : 8; for (int d = a; d < z; d++) for (int o : RAYOS[s][d]) { if (t[o] == 0) { if (!soloCapturas) m[n++] = s | o << 6; } else { if ((t[o] & 8) != c) m[n++] = s | o << 6; break; } } }
            }
        } return n;
    }
    private static int corona(int[] m, int n, int s, int o) { for (int q = DAMA; q >= CABALLO; q--) m[n++] = s | o << 6 | q << 12; return n; }

    /** Todas las jugadas permitidas por el reglamento. */
    public int legales(int[] m) { int n = seudo(m, false), k = 0; long[] d = new long[2]; for (int i = 0; i < n; i++) { hacer(m[i], d); if (!atacada(rey[turnoNegro ? 0 : 1], turnoNegro)) m[k++] = m[i]; deshacer(m[i], d); } return k; }
    public int[] legales() { int[] m = new int[256]; return java.util.Arrays.copyOf(m, legales(m)); }

    /** d guarda lo necesario para volver atras. */
    void hacer(int j, long[] d) {
        int a = j & 63, b = j >> 6 & 63, q = t[a], c = t[b], n = turnoNegro ? 1 : 0; d[0] = clave; d[1] = c | (long) enroques << 8 | (long) (alPaso + 1) << 16 | (long) reloj << 24;
        if (alPaso >= 0) clave ^= ZP[alPaso & 7]; alPaso = -1; clave ^= Z[q][a]; if (c != 0) clave ^= Z[c][b]; t[a] = 0; int r = corona(j); if (r != 0) r |= q & 8; else r = q; t[b] = r; clave ^= Z[r][b]; reloj = c != 0 || (q & 7) == PEON ? 0 : reloj + 1;
        switch (j & 3 << 16) {
            case AL_PASO -> { int o = b + (turnoNegro ? 8 : -8); clave ^= Z[t[o]][o]; t[o] = 0; }
            case DOBLE -> { int o = (a + b) / 2; int p = PEON | (q & 8 ^ 8), x = b & 7; if (x > 0 && t[b - 1] == p || x < 7 && t[b + 1] == p) { alPaso = o; clave ^= ZP[x]; } }
            case ENROQUE -> { int o = b > a ? b + 1 : b - 2, h = b > a ? b - 1 : b + 1, w = t[o]; t[o] = 0; t[h] = w; clave ^= Z[w][o] ^ Z[w][h]; }
            default -> { }
        }
        if ((q & 7) == REY) rey[n] = b; int e = enroques & QUITA[a] & QUITA[b]; if (e != enroques) { clave ^= ZE[enroques] ^ ZE[e]; enroques = e; } turnoNegro = !turnoNegro; clave ^= ZT; if (!turnoNegro) numero++;
    }
    void deshacer(int j, long[] d) {
        if (!turnoNegro) numero--; turnoNegro = !turnoNegro; int a = j & 63, b = j >> 6 & 63, q = t[b], n = turnoNegro ? 1 : 0; if (corona(j) != 0) q = PEON | q & 8; t[a] = q; t[b] = (int) (d[1] & 255);
        switch (j & 3 << 16) {
            case AL_PASO -> t[b + (turnoNegro ? 8 : -8)] = PEON | q & 8 ^ 8;
            case ENROQUE -> { int o = b > a ? b + 1 : b - 2, h = b > a ? b - 1 : b + 1; t[o] = t[h]; t[h] = 0; }
            default -> { }
        }
        if ((q & 7) == REY) rey[n] = a; enroques = (int) (d[1] >> 8 & 255); alPaso = (int) (d[1] >> 16 & 255) - 1; reloj = (int) (d[1] >> 24); clave = d[0];
    }
    /** Pasa el turno (solo para que el bot piense). */
    void pasar(long[] d) { d[0] = clave; d[1] = (long) (alPaso + 1) << 16 | (long) reloj << 24; if (alPaso >= 0) clave ^= ZP[alPaso & 7]; alPaso = -1; reloj++; turnoNegro = !turnoNegro; clave ^= ZT; }
    void volver(long[] d) { turnoNegro = !turnoNegro; alPaso = (int) (d[1] >> 16 & 255) - 1; reloj = (int) (d[1] >> 24); clave = d[0]; }
    public void jugar(int j) { hacer(j, new long[2]); }

    /** Pieza que se come una jugada, o 0. */ public int comida(int j) { return marca(j) == AL_PASO ? t[(desde(j) & 56) | (hasta(j) & 7)] : t[hasta(j)]; }
    /** Casilla donde estaba la pieza comida. */ public int lugarComida(int j) { return marca(j) == AL_PASO ? (desde(j) & 56) | (hasta(j) & 7) : hasta(j); }

    /** Nadie puede dar mate con lo que queda: rey solo, una pieza menor, o solo alfiles del mismo color de casilla. */
    public boolean sinMaterial() {
        int menores = 0, caballos = 0, claros = 0, oscuros = 0; for (int s = 0; s < 64; s++) switch (t[s] & 7) { case 0, REY -> { } case CABALLO -> { caballos++; menores++; } case ALFIL -> { menores++; if (((s & 7) + (s >> 3) & 1) != 0) claros++; else oscuros++; } default -> { return false; } }
        return menores <= 1 || caballos == 0 && (claros == 0 || oscuros == 0);
    }
    /** Cuenta las posiciones a una profundidad; sirve para comprobar las reglas contra numeros conocidos. */
    public long contar(int prof) { if (prof == 0) return 1; int[] m = new int[256]; int n = seudo(m, false); long r = 0; long[] d = new long[2]; for (int i = 0; i < n; i++) { hacer(m[i], d); if (!atacada(rey[turnoNegro ? 0 : 1], turnoNegro)) r += contar(prof - 1); deshacer(m[i], d); } return r; }
    boolean claveBien() { return clave == calcular(); }
}
