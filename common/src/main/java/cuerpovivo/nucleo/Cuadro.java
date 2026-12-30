package cuerpovivo.nucleo;

/** Un momento de la animacion como lista de numeros: por eso se pueden mezclar unos con otros sin saltos. Angulos en grados. */
public final class Cuadro {
    /** Cadera: lugar y giro. Pecho: giro que se suma al de la cadera. Cabeza: giro que se suma a donde mira. */
    public static final int CX = 0, CY = 1, CZ = 2, CP = 3, CG = 4, CR = 5, PP = 6, PG = 7, PR = 8, KP = 9, KG = 10, KR = 11;
    /** Pie: donde apoya (x, altura sobre el piso, z) y cuanto abre la rodilla. */
    public static final int PIE = 12, Y = 1, Z = 2, ABRE = 3, POR_PIE = 4;
    /** Brazo: hombro (adelante -), hacia adentro (-), abrir (+), codo, giro del brazo sobre si mismo, muneca, hombro arriba, hombro adelante, y la mano fija en un lugar. */
    public static final int BRAZO = PIE + 2 * POR_PIE, BP = 0, BG = 1, BR = 2, BC = 3, BT = 4, BM = 5, HA = 6, HF = 7, FIJA = 8, FX = 9, FY = 10, FZ = 11, FCODO = 12, POR_BRAZO = 13;
    public static final int TOTAL = BRAZO + 2 * POR_BRAZO;
    public final float[] v = new float[TOTAL];

    public Cuadro limpiar() { java.util.Arrays.fill(v, 0); return this; }
    public Cuadro hacia(Cuadro o, float t) { if (t > 0) for (int i = 0; i < TOTAL; i++) v[i] += (o.v[i] - v[i]) * t; return this; }
    /** lado 0 = derecha, 1 = izquierda. Los costados se escriben siempre como si fuera la derecha: positivo = hacia afuera. */
    public void pie(int lado, float afuera, float alto, float z, float abre) { int i = PIE + lado * POR_PIE; v[i] = lado == 0 ? -afuera : afuera; v[i + Y] = alto; v[i + Z] = z; v[i + ABRE] = abre; }
    public void brazo(int lado, float p, float g, float r, float codo, float t, float m) { int i = BRAZO + lado * POR_BRAZO; v[i] = p; v[i + BG] = g; v[i + BR] = r; v[i + BC] = codo; v[i + BT] = t; v[i + BM] = m; }
    public void mano(int lado, float fija, float x, float y, float z, float codo) { int i = BRAZO + lado * POR_BRAZO; v[i + FIJA] = fija; v[i + FX] = x; v[i + FY] = y; v[i + FZ] = z; v[i + FCODO] = codo; }
    public void hombro(int lado, float arriba, float adelante) { int i = BRAZO + lado * POR_BRAZO; v[i + HA] = arriba; v[i + HF] = adelante; }
}
