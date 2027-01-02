package novia.core;

/** Matriz de giro y lugar, sin depender del juego: asi la figura se puede dibujar tambien afuera. */
public final class Mat {
    public float a = 1, b, c, x, d, e = 1, f, y, g, h, i = 1, z;
    public Mat copia() { Mat m = new Mat(); m.a = a; m.b = b; m.c = c; m.x = x; m.d = d; m.e = e; m.f = f; m.y = y; m.g = g; m.h = h; m.i = i; m.z = z; return m; }
    public Mat mover(float p, float q, float r) { x += a * p + b * q + c * r; y += d * p + e * q + f * r; z += g * p + h * q + i * r; return this; }
    public Mat escala(float k) { a *= k; b *= k; c *= k; d *= k; e *= k; f *= k; g *= k; h *= k; i *= k; return this; }
    private void por(float a2, float b2, float c2, float d2, float e2, float f2, float g2, float h2, float i2) {
        float p = a * a2 + b * d2 + c * g2, q = a * b2 + b * e2 + c * h2, r = a * c2 + b * f2 + c * i2; a = p; b = q; c = r; p = d * a2 + e * d2 + f * g2; q = d * b2 + e * e2 + f * h2; r = d * c2 + e * f2 + f * i2; d = p; e = q; f = r; p = g * a2 + h * d2 + i * g2; q = g * b2 + h * e2 + i * h2; r = g * c2 + h * f2 + i * i2; g = p; h = q; i = r;
    }
    /** Primero gira sobre x, despues y, despues z, como los modelos del juego. */
    public Mat girar(float rx, float ry, float rz) {
        if (rz != 0) { float s = (float) Math.sin(rz), k = (float) Math.cos(rz); por(k, -s, 0, s, k, 0, 0, 0, 1); } if (ry != 0) { float s = (float) Math.sin(ry), k = (float) Math.cos(ry); por(k, 0, s, 0, 1, 0, -s, 0, k); } if (rx != 0) { float s = (float) Math.sin(rx), k = (float) Math.cos(rx); por(1, 0, 0, 0, k, -s, 0, s, k); } return this;
    }
}
