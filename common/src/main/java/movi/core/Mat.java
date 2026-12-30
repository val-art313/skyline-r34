package movi.core;

/** Matrices de 3x3 (por filas), con los mismos ejes que el modelo del juego: y para abajo, -z para adelante. */
public final class Mat {
    private Mat() { }
    public static final float G = (float) (Math.PI / 180);
    public static float sen(float a) { return (float) Math.sin(a); }
    public static float cos(float a) { return (float) Math.cos(a); }
    /** Igual que rotationZYX del juego: primero x, despues y, despues z. En grados. */
    public static float[] rot(float x, float y, float z) {
        float a = cos(x * G), b = sen(x * G), c = cos(y * G), d = sen(y * G), e = cos(z * G), f = sen(z * G);
        return new float[]{c * e, b * d * e - a * f, a * d * e + b * f, c * f, b * d * f + a * e, a * d * f - b * e, -d, b * c, a * c};
    }
    public static float[] por(float[] a, float[] b) {
        float[] r = new float[9]; for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) r[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j]; return r;
    }
    public static float[] v(float[] m, float x, float y, float z) { return new float[]{m[0] * x + m[1] * y + m[2] * z, m[3] * x + m[4] * y + m[5] * z, m[6] * x + m[7] * y + m[8] * z}; }
    /** Los tres angulos (radianes) que vuelven a dar esta matriz. */
    public static void angulos(float[] m, float[] sale, int o) {
        float s = Math.max(-1, Math.min(1, -m[6])); sale[o + 1] = (float) Math.asin(s);
        if (Math.abs(s) < .9999F) { sale[o] = (float) Math.atan2(m[7], m[8]); sale[o + 2] = (float) Math.atan2(m[3], m[0]); } else { sale[o] = (float) Math.atan2(-m[5], m[4]); sale[o + 2] = 0; }
    }
    static float[] cruz(float[] a, float[] b) { return new float[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]}; }
    static float punto(float[] a, float[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
    static float[] uno(float[] a) { float l = (float) Math.sqrt(punto(a, a)); if (l < 1e-6F) return new float[]{0, 1, 0}; return new float[]{a[0] / l, a[1] / l, a[2] / l}; }
    public static float mezcla(float a, float b, float t) { return a + (b - a) * t; }
    public static float entre(float v, float a, float b) { return v < a ? a : Math.min(v, b); }
    public static float suave(float t) { t = entre(t, 0, 1); return t * t * (3 - 2 * t); }
    /** Acerca un valor a otro sin saltos, sin importar los cuadros por segundo. */
    public static float sigue(float v, float meta, float rapidez, float dt) { return v + (meta - v) * (1 - (float) Math.exp(-rapidez * dt)); }
}
