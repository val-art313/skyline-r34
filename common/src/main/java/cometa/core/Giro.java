package cometa.core;

/** Rotacion de 3x3 (por filas) con lo justo para armar poses. */
public final class Giro {
    public final float a, b, c, d, e, f, g, h, i;
    public static final Giro NADA = new Giro(1, 0, 0, 0, 1, 0, 0, 0, 1);
    public Giro(float a, float b, float c, float d, float e, float f, float g, float h, float i) { this.a = a; this.b = b; this.c = c; this.d = d; this.e = e; this.f = f; this.g = g; this.h = h; this.i = i; }
    private static float s(float g) { return (float) Math.sin(Math.toRadians(g)); }
    private static float k(float g) { return (float) Math.cos(Math.toRadians(g)); }
    /** En grados. */
    public static Giro x(float r) { float s = s(r), c = k(r); return new Giro(1, 0, 0, 0, c, -s, 0, s, c); }
    public static Giro y(float r) { float s = s(r), c = k(r); return new Giro(c, 0, s, 0, 1, 0, -s, 0, c); }
    public static Giro z(float r) { float s = s(r), c = k(r); return new Giro(c, -s, 0, s, c, 0, 0, 0, 1); }
    /** Igual que las piezas de los modelos del juego: Z * Y * X. */
    public static Giro zyx(float x, float y, float z) { return z(z).por(y(y)).por(x(x)); }
    public Giro por(Giro o) { return new Giro(a * o.a + b * o.d + c * o.g, a * o.b + b * o.e + c * o.h, a * o.c + b * o.f + c * o.i, d * o.a + e * o.d + f * o.g, d * o.b + e * o.e + f * o.h, d * o.c + e * o.f + f * o.i, g * o.a + h * o.d + i * o.g, g * o.b + h * o.e + i * o.h, g * o.c + h * o.f + i * o.i); }
    public float px(float x, float y, float z) { return a * x + b * y + c * z; }
    public float py(float x, float y, float z) { return d * x + e * y + f * z; }
    public float pz(float x, float y, float z) { return g * x + h * y + i * z; }
    /** La misma rotacion vista desde el modelo del jugador, que tiene Y y Z al reves. */
    public Giro alModelo() { return new Giro(a, -b, -c, -d, e, f, -g, h, i); }
    /** Angulos en radianes, en el orden de las piezas del juego. */
    public void angulos(float[] o, int p) { float sy = Math.max(-1, Math.min(1, -g)); o[p + 1] = (float) Math.asin(sy); if (Math.abs(sy) > .99999F) { o[p] = (float) Math.atan2(-f, e); o[p + 2] = 0; } else { o[p] = (float) Math.atan2(h, i); o[p + 2] = (float) Math.atan2(d, a); } }
}
