package clown.core;

/** Matriz de 3x4 (giro, tamanio y lugar), sin depender del juego. */
public final class Mat {
    public final float[] m = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
    public Mat igual(Mat o) { System.arraycopy(o.m, 0, m, 0, 12); return this; }
    public Mat por(float a, float b, float c, float d, float e, float f, float g, float h, float i) {
        for (int r = 0; r < 12; r += 4) { float x = m[r], y = m[r + 1], z = m[r + 2]; m[r] = x * a + y * d + z * g; m[r + 1] = x * b + y * e + z * h; m[r + 2] = x * c + y * f + z * i; } return this;
    }
    public Mat mueve(float x, float y, float z) { for (int r = 0; r < 12; r += 4) m[r + 3] += m[r] * x + m[r + 1] * y + m[r + 2] * z; return this; }
    public Mat gx(float g) { float a = (float) Math.toRadians(g), c = (float) Math.cos(a), s = (float) Math.sin(a); return por(1, 0, 0, 0, c, -s, 0, s, c); }
    public Mat gy(float g) { float a = (float) Math.toRadians(g), c = (float) Math.cos(a), s = (float) Math.sin(a); return por(c, 0, s, 0, 1, 0, -s, 0, c); }
    public Mat gz(float g) { float a = (float) Math.toRadians(g), c = (float) Math.cos(a), s = (float) Math.sin(a); return por(c, -s, 0, s, c, 0, 0, 0, 1); }
    public Mat escala(float x, float y, float z) { return por(x, 0, 0, 0, y, 0, 0, 0, z); }
    public float x(float a, float b, float c) { return m[0] * a + m[1] * b + m[2] * c + m[3]; }
    public float y(float a, float b, float c) { return m[4] * a + m[5] * b + m[6] * c + m[7]; }
    public float z(float a, float b, float c) { return m[8] * a + m[9] * b + m[10] * c + m[11]; }
}
