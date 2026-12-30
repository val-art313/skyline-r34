package movi.core;

/**
 * Dobla una caja (brazo, pierna o torso) por el medio. La articulacion es un tramo de 3 pixeles: la mitad del angulo se dobla
 * en cada borde, con el corte en bisel, asi no quedan huecos ni se afina.
 */
public final class Doblez {
    public static final float R = 1.5F;
    /** Donde esta la articulacion de cada parte, medida desde su eje. */
    public static final float CODO = 4, RODILLA = 6, CINTURA = 7;
    private Doblez() { }
    /** Lleva el punto (y, z) de la caja derecha a la doblada. a en radianes, j es la altura de la articulacion. */
    public static void punto(float y, float z, float a, float j, float[] sale) {
        float a1 = j - R, b1 = j + R, m = a / 2, t = (float) Math.tan(a / 4);
        if (y <= a1 + 1e-4F) { sale[0] = y + (Math.abs(y - a1) < 1e-3F ? -z * t : 0); sale[1] = z; return; }
        float cy, cz, d, g;
        if (y < b1 - 1e-4F) { cy = a1; cz = 0; d = y - a1; g = m; } else { cy = a1 + 2 * R * Mat.cos(m); cz = 2 * R * Mat.sen(m); d = y - b1; g = a; if (d < 1e-3F) d = z * t; }
        float c = Mat.cos(g), s = Mat.sen(g); sale[0] = cy + d * c - z * s; sale[1] = cz + d * s + z * c;
    }
    /** Cuanto gira la caja a esa altura. */
    public static float giro(float y, float a, float j) { return y <= j - R + 1e-4F ? 0 : y < j + R - 1e-4F ? a / 2 : a; }
    /** Angulo necesario para que la punta (a largo l) quede a distancia d del eje. Siempre positivo. */
    static float angulo(float d, float l, float j) {
        float lo = 0, hi = 2.9F; for (int i = 0; i < 22; i++) { float m = (lo + hi) / 2; if (largo(m, l, j) > d) lo = m; else hi = m; } return (lo + hi) / 2;
    }
    private static float largo(float a, float l, float j) { float y = j - R + 2 * R * Mat.cos(a / 2) + (l - j - R) * Mat.cos(a), z = 2 * R * Mat.sen(a / 2) + (l - j - R) * Mat.sen(a); return (float) Math.sqrt(y * y + z * z); }
}
