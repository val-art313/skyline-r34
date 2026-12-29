package clown.core;

/** Cuentas de las animaciones. */
public final class Curva {
    private Curva() { }
    public static float corta(float t, float a, float b) { return Math.max(a, Math.min(b, t)); }
    public static float suave(float t) { t = corta(t, 0, 1); return t * t * (3 - 2 * t); }
    public static float tramo(float t, float a, float b) { return suave((t - a) / (b - a)); }
    public static float lin(float t, float a, float b) { return corta((t - a) / (b - a), 0, 1); }
    /** Llega, se pasa un poco y vuelve. */
    public static float rebote(float t, float a, float b) { t = lin(t, a, b); if (t <= 0) return 0; if (t >= 1) return 1; return 1 - (float) (Math.pow(2, -9 * t) * Math.cos(t * 10.5)) ; }
    public static float mezcla(float a, float b, float t) { return a + (b - a) * t; }
    public static float azar(int k) { k = k * 374761393 + 668265263; k = (k ^ k >>> 13) * 1274126177; return ((k ^ k >>> 16) & 0xFFFF) / 65535F; }
    public static float seno(double g) { return (float) Math.sin(g); }
    /** Valores por tiempo: {t0, v0, t1, v1...}, con paradas suaves en cada uno. */
    public static float ruta(float t, float... q) { if (t <= q[0]) return q[1]; for (int k = 2; k < q.length; k += 2) if (t <= q[k]) return mezcla(q[k - 1], q[k + 1], suave((t - q[k - 2]) / (q[k] - q[k - 2]))); return q[q.length - 1]; }
}
