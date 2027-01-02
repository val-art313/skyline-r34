package cuerpovivo.nucleo;

/** Un momento de la animacion como lista de numeros: por eso se pueden mezclar unos con otros sin saltos. Angulos en grados. */
public final class Cuadro {
    /** Cadera: lugar y giro. Pecho: giro que se suma al de la cadera. Cabeza: giro que se suma a donde mira. BAJA: cuanto baja el torso sobre las piernas. ALTO: cuanto se aplasta (-) o se estira (+) el torso. */
    public static final int CX = 0, CY = 1, CZ = 2, CP = 3, CG = 4, CR = 5, PP = 6, PG = 7, PR = 8, KP = 9, KG = 10, KR = 11, BAJA = 12, ALTO = 13;
    /** Pierna: adelante (-) o atras (+), girar la punta, abrir, y cuanto se corre de la cadera (abajo, atras y a la izquierda). */
    public static final int PIERNA = 14, LP = 0, LG = 1, LR = 2, LY = 3, LZ = 4, LX = 5, POR_PIERNA = 6;
    /** Brazo: hombro (adelante -), hacia adentro (-), abrir (+), muneca, hombro arriba, hombro adelante, la mano apuntando a un lugar fijo, y hombro a la izquierda. */
    public static final int BRAZO = PIERNA + 2 * POR_PIERNA, BP = 0, BG = 1, BR = 2, BM = 3, HA = 4, HF = 5, FIJA = 6, FX = 7, FY = 8, FZ = 9, HX = 10, POR_BRAZO = 11;
    public static final int TOTAL = BRAZO + 2 * POR_BRAZO;
    public final float[] v = new float[TOTAL];

    public Cuadro limpiar() { java.util.Arrays.fill(v, 0); return this; }
    public Cuadro hacia(Cuadro o, float t) { if (t > 0) for (int i = 0; i < TOTAL; i++) v[i] += (o.v[i] - v[i]) * t; return this; }
    /** lado 0 = derecha, 1 = izquierda. Los costados se escriben siempre como si fuera la derecha. */
    public void pierna(int lado, float p, float abre, float punta) { int i = PIERNA + lado * POR_PIERNA; v[i] = p; v[i + LR] = abre; v[i + LG] = punta; }
    public void brazo(int lado, float p, float g, float r, float m) { int i = BRAZO + lado * POR_BRAZO; v[i] = p; v[i + BG] = g; v[i + BR] = r; v[i + BM] = m; }
    public void mano(int lado, float fija, float x, float y, float z) { int i = BRAZO + lado * POR_BRAZO; v[i + FIJA] = fija; v[i + FX] = x; v[i + FY] = y; v[i + FZ] = z; }
    public void hombro(int lado, float arriba, float adelante) { int i = BRAZO + lado * POR_BRAZO; v[i + HA] = arriba; v[i + HF] = adelante; }
}
