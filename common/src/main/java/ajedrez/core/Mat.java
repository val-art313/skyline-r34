package ajedrez.core;

/** Transformacion de 3x4 (giro, tamano y lugar), por filas. */
public final class Mat {
    public float a = 1, b, c, x, d, e = 1, f, y, g, h, i = 1, z;
    public Mat() { } public Mat(Mat o) { a = o.a; b = o.b; c = o.c; x = o.x; d = o.d; e = o.e; f = o.f; y = o.y; g = o.g; h = o.h; i = o.i; z = o.z; }
    public Mat por(float A, float B, float C, float X, float D, float E, float F, float Y, float G, float H, float I, float Z) {
        float q0 = a * A + b * D + c * G, q1 = a * B + b * E + c * H, q2 = a * C + b * F + c * I, q3 = a * X + b * Y + c * Z + x, r0 = d * A + e * D + f * G, r1 = d * B + e * E + f * H, r2 = d * C + e * F + f * I, r3 = d * X + e * Y + f * Z + y, s0 = g * A + h * D + i * G, s1 = g * B + h * E + i * H, s2 = g * C + h * F + i * I, s3 = g * X + h * Y + i * Z + z;
        a = q0; b = q1; c = q2; x = q3; d = r0; e = r1; f = r2; y = r3; g = s0; h = s1; i = s2; z = s3; return this;
    }
    public Mat mover(double X, double Y, double Z) { return por(1, 0, 0, (float) X, 0, 1, 0, (float) Y, 0, 0, 1, (float) Z); }
    public Mat escala(double s) { return escala(s, s, s); } public Mat escala(double p, double q, double r) { return por((float) p, 0, 0, 0, 0, (float) q, 0, 0, 0, 0, (float) r, 0); }
    public Mat giraY(double r) { float s = (float) Math.sin(r), k = (float) Math.cos(r); return por(k, 0, s, 0, 0, 1, 0, 0, -s, 0, k, 0); }
    public Mat giraX(double r) { float s = (float) Math.sin(r), k = (float) Math.cos(r); return por(1, 0, 0, 0, 0, k, -s, 0, 0, s, k, 0); }
    public Mat giraZ(double r) { float s = (float) Math.sin(r), k = (float) Math.cos(r); return por(k, -s, 0, 0, s, k, 0, 0, 0, 0, 1, 0); }
    /** Gira alrededor de un punto. */ public Mat en(float[] p, double rx, double ry, double rz) { return mover(p[0], p[1], p[2]).giraY(ry).giraX(rx).giraZ(rz).mover(-p[0], -p[1], -p[2]); }
}
