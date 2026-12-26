package garras.core;

import java.util.Arrays;

/** Las cajas solidas que hay alrededor del jugador. */
public final class Terreno {
    private double[] c = new double[6 * 256]; private int n;
    public void vaciar() { n = 0; }
    public int cantidad() { return n; }
    public void caja(double x0, double y0, double z0, double x1, double y1, double z1) {
        if ((n + 1) * 6 > c.length) c = Arrays.copyOf(c, c.length * 2);
        int i = n++ * 6; c[i] = x0; c[i + 1] = y0; c[i + 2] = z0; c[i + 3] = x1; c[i + 4] = y1; c[i + 5] = z1;
    }

    /** Donde toca un rayo: el punto, para donde mira esa cara y a que distancia. */
    public record Toque(Vec p, Vec n, double d) { }
    public Toque rayo(Vec o, Vec dir, double max) {
        double best = max; int cara = -1; double[] a = {o.x(), o.y(), o.z()}, d = {dir.x(), dir.y(), dir.z()};
        for (int i = 0; i < n; i++) {
            double t0 = 0, t1 = best; int k0 = -1; int b = i * 6; boolean ok = true;
            for (int k = 0; k < 3 && ok; k++) {
                if (Math.abs(d[k]) < 1e-9) { ok = a[k] >= c[b + k] && a[k] <= c[b + k + 3]; continue; }
                double p = (c[b + k] - a[k]) / d[k], q = (c[b + k + 3] - a[k]) / d[k]; int f = k * 2; if (p > q) { double t = p; p = q; q = t; f++; }
                if (p > t0) { t0 = p; k0 = f; } if (q < t1) t1 = q; if (t0 > t1) ok = false;
            }
            if (ok && k0 >= 0 && t0 < best) { best = t0; cara = k0; }
        }
        if (cara < 0) return null; double s = (cara & 1) == 0 ? -1 : 1; int k = cara >> 1;
        return new Toque(o.mas(dir, best), new Vec(k == 0 ? s : 0, k == 1 ? s : 0, k == 2 ? s : 0), best);
    }
    /** Hay algo solido en ese punto. */
    public boolean dentro(Vec p, double m) {
        for (int i = 0, b = 0; i < n; i++, b += 6) if (p.x() > c[b] - m && p.x() < c[b + 3] + m && p.y() > c[b + 1] - m && p.y() < c[b + 4] + m && p.z() > c[b + 2] - m && p.z() < c[b + 5] + m) return true;
        return false;
    }
    /** Lo que hay que mover ese punto para sacarlo de adentro de un bloque. */
    public Vec sacar(Vec p) {
        for (int i = 0, b = 0; i < n; i++, b += 6) if (p.x() > c[b] && p.x() < c[b + 3] && p.y() > c[b + 1] && p.y() < c[b + 4] && p.z() > c[b + 2] && p.z() < c[b + 5]) {
            double[] q = {p.x(), p.y(), p.z()}; double best = 9; int f = 0; for (int k = 0; k < 6; k++) { double d = Math.abs(q[k % 3] - c[b + k]); int e = k; if (d < best && !tapada(b, e)) { best = d; f = e; } }
            double s = f < 3 ? -best - .05 : best + .05; return new Vec(f % 3 == 0 ? s : 0, f % 3 == 1 ? s : 0, f % 3 == 2 ? s : 0); }
        return Vec.CERO;
    }
    private boolean tapada(int b, int f) { double x = (c[b] + c[b + 3]) / 2, y = (c[b + 1] + c[b + 4]) / 2, z = (c[b + 2] + c[b + 5]) / 2, v = c[b + f] + (f < 3 ? -.05 : .05); return dentro(new Vec(f % 3 == 0 ? v : x, f % 3 == 1 ? v : y, f % 3 == 2 ? v : z), 0); }

    /** Lo mas cercano al cuerpo en cada una de las seis direcciones. */
    public static final class Contactos {
        /** 0 este, 1 oeste, 2 piso, 3 techo, 4 sur, 5 norte (hacia donde empuja cada uno). */
        public final double[] d = new double[6]; public final Vec[] dir = new Vec[6];
        public int mejor(boolean piso) { int b = -1; for (int k = 0; k < 6; k++) if ((piso || k != 2) && dir[k] != null && (b < 0 || d[k] < d[b])) b = k; return b; }
    }
    /** pies: donde estan los pies; el cuerpo es una capsula de 1.8 de alto y .3 de radio. */
    public Contactos contactos(Vec pies, double max) {
        Contactos r = new Contactos(); Arrays.fill(r.d, max); double y0 = pies.y() + .3, y1 = pies.y() + 1.5;
        for (int i = 0, b = 0; i < n; i++, b += 6) {
            double dx = pies.x() - Math.max(c[b], Math.min(c[b + 3], pies.x())), dz = pies.z() - Math.max(c[b + 2], Math.min(c[b + 5], pies.z())), dy = c[b + 1] > y1 ? y1 - c[b + 1] : c[b + 4] < y0 ? y0 - c[b + 4] : 0;
            double l = Math.sqrt(dx * dx + dy * dy + dz * dz), e = l - .3; if (l < 1e-6 || e >= max) continue;
            double ax = Math.abs(dx), ay = Math.abs(dy), az = Math.abs(dz); int k = ay >= ax && ay >= az ? (dy > 0 ? 2 : 3) : ax >= az ? (dx > 0 ? 0 : 1) : (dz > 0 ? 4 : 5);
            if (e < r.d[k] - 1e-9 || r.dir[k] == null) { r.d[k] = e; r.dir[k] = new Vec(dx / l, dy / l, dz / l); }
        }
        return r;
    }
}
