package garras.core;

/** El recorrido de un brazo: una curva suave que mide siempre lo mismo que el brazo. */
final class Curva {
    static final int N = 28; final double[] x = new double[N + 1], y = new double[N + 1], z = new double[N + 1], s = new double[N + 1]; private Vec a, b, c, d;
    /** a: enchufe, u: para donde sale; d: muneca, e: para donde apunta la garra; onda: cuanto se atrasa el medio. */
    void armar(Vec a, Vec u, Vec d, Vec e, Vec onda, double largo) {
        this.a = a; this.d = d; double dist = a.hasta(d), lo = 0, hi = Math.min(Math.max(1, largo) * 1.6, dist * .62 + .3); Vec o = onda.por(4 / 3.0);
        for (int i = 0; i < 12; i++) { double k = (lo + hi) / 2; b = a.mas(u, k * .8).mas(o); c = d.mas(e, -k).mas(o); if (medir(10) < largo) lo = k; else hi = k; }
        double k = Math.max((lo + hi) / 2, dist * .12); b = a.mas(u, k * .8).mas(o); c = d.mas(e, -k).mas(o); double l = 0;
        for (int i = 0; i <= N; i++) { double t = i / (double) N, q = 1 - t, w0 = q * q * q, w1 = 3 * q * q * t, w2 = 3 * q * t * t, w3 = t * t * t; x[i] = w0 * a.x() + w1 * b.x() + w2 * c.x() + w3 * d.x(); y[i] = w0 * a.y() + w1 * b.y() + w2 * c.y() + w3 * d.y(); z[i] = w0 * a.z() + w1 * b.z() + w2 * c.z() + w3 * d.z();
            if (i > 0) { double p = x[i] - x[i - 1], g = y[i] - y[i - 1], h = z[i] - z[i - 1]; l += Math.sqrt(p * p + g * g + h * h); } s[i] = l; }
    }
    Vec en(double t) { double q = 1 - t; return a.por(q * q * q).mas(b, 3 * q * q * t).mas(c, 3 * q * t * t).mas(d, t * t * t); }
    private double medir(int n) { double l = 0; Vec p = a; for (int i = 1; i <= n; i++) { Vec q = en(i / (double) n); l += p.hasta(q); p = q; } return l; }
    double largo() { return s[N]; }
    /** El punto que esta a esa distancia del enchufe. r: donde queda, como indice con decimales. */
    double indice(double dist) { if (dist <= 0) return 0; if (dist >= s[N]) return N; int i = 0; while (s[i + 1] < dist) i++; return i + (dist - s[i]) / Math.max(1e-9, s[i + 1] - s[i]); }
}
