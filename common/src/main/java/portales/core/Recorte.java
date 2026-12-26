package portales.core;

/**
 * Dibuja un lugar lejano adentro de un circulo, sin usar funciones especiales de la placa de video.
 * Todo va en ejes del portal (plano z=0, centro en 0,0). Cada cara del otro lado se corre sobre el rayo que va al ojo hasta
 * quedar pegada al plano del portal: en pantalla cae en el mismo lugar, pero no choca con las paredes que haya detras.
 */
public final class Recorte {
    /** Recibe un vertice: posicion en ejes del portal, textura y tono (0..1) por el que se multiplica el color. */
    public interface Salida { void vertex(double x, double y, double z, float u, float v, float shade, int quad); }
    /** Por vertice: x, y, profundidad, u, v, tono. */ public static final int F = 6;
    public static final double SLAB = .30, NEAR = .14;
    private static final int SIDES = 28;
    private final double[] cos = new double[SIDES], sin = new double[SIDES];
    private double ex, ey, dist, sign, radius, push; private boolean all, none;
    private double[] a = new double[64 * F], b = new double[64 * F]; private int n;

    public Recorte() { for (int i = 0; i < SIDES; i++) { double t = (i + .5) * Math.PI * 2 / SIDES; cos[i] = Math.cos(t); sin[i] = Math.sin(t); } }

    /** Ojo en ejes del portal, radio visible. through: el ojo ya paso el plano pero todavia se dibuja como antes de cruzar; side es el lado de antes. */
    public void eye(double x, double y, double z, double r, boolean through, int side) {
        ex = x; ey = y; radius = r; sign = through ? side : z >= 0 ? 1 : -1; dist = z * sign; none = !through && dist < .02 && x * x + y * y > r * r; all = through || dist < .02; push = Math.max(0, NEAR - dist);
    }
    /** +1 si se mira desde el frente. */ public double sign() { return sign; }
    public double depth(double z) { return -z * sign; }
    private double slab(double d) { return .015 + push + (dist < 0 ? .13 : SLAB - .02) * d / (d + 14); }
    /** Descarte rapido con la esfera que envuelve a la cara. */
    public boolean misses(double x, double y, double z, double r) {
        if (none) return true; double d = -z * sign; if (d + r < 0 || dist + d + r < .02) return true; if (all) return false; double back = dist + d - r; if (back < .05) return false;
        double k = dist / (dist + d), u = ex + (x - ex) * k, v = ey + (y - ey) * k, m = radius + r * dist / back * (1 + Math.hypot(x - ex, y - ey) / (dist + d)) + .02; return u * u + v * v > m * m;
    }

    /** q: 4 vertices de (x, y, z, u, v, tono). */
    public void quad(double[] q, int id, Salida out) { if (none) return;
        double lo = 1e9, hi = -1e9; for (int i = 0; i < 4; i++) { double d = dist - q[i * F + 2] * sign; lo = Math.min(lo, d); hi = Math.max(hi, d); }
        double near = Math.max(.06, dist + .001); if (hi <= near) return; double ratio = hi / Math.max(near, lo); int cut = ratio < 1.12 ? 1 : (int) Math.min(8, Math.ceil(Math.log(ratio) * 5));
        if (cut == 1) { for (int i = 0; i < 4; i++) for (int k = 0; k < F; k++) a[i * F + k] = q[i * F + k]; n = 4; poly(id, out); return; }
        for (int i = 0; i < cut; i++) for (int j = 0; j < cut; j++) { mix(q, (double) i / cut, (double) j / cut, 0); mix(q, (i + 1.) / cut, (double) j / cut, 1); mix(q, (i + 1.) / cut, (j + 1.) / cut, 2); mix(q, (double) i / cut, (j + 1.) / cut, 3); n = 4; poly(id, out); }
    }
    private void mix(double[] q, double s, double t, int to) { for (int k = 0; k < F; k++) a[to * F + k] = (q[k] * (1 - s) + q[F + k] * s) * (1 - t) + (q[3 * F + k] * (1 - s) + q[2 * F + k] * s) * t; }

    private void poly(int id, Salida out) {
        double near = Math.max(.06, dist + .001) - dist; // profundidad minima detras del plano
        for (int i = 0; i < n; i++) a[i * F + 2] = -a[i * F + 2] * sign; clip(near); if (n < 3) return;
        for (int i = 0; i < n; i++) { int o = i * F; double d = a[o + 2], k = all ? 1 : dist / (dist + d); a[o] = ex + (a[o] - ex) * k; a[o + 1] = ey + (a[o + 1] - ey) * k; }
        if (!all) { double r2 = radius * radius * .985; boolean in = true; for (int i = 0; i < n; i++) { double u = a[i * F], v = a[i * F + 1]; if (u * u + v * v > r2) in = false; }
            if (!in) for (int s = 0; s < SIDES && n >= 3; s++) side(cos[s], sin[s], radius); if (n < 3) return; }
        // de vuelta al espacio: sobre el rayo del ojo, apenas detras del plano
        for (int i = 0; i < n; i++) { int o = i * F; double d = a[o + 2], s = slab(d), k = all ? (dist + s) / (dist + d) : (dist + s) / dist; a[o] = ex + (a[o] - ex) * k; a[o + 1] = ey + (a[o + 1] - ey) * k; a[o + 2] = -s * sign; }
        for (int i = 1; i + 1 < n; i += 2) { put(0, id, out); put(i, id, out); put(i + 1, id, out); put(i + 2 < n ? i + 2 : i + 1, id, out); }
    }
    private void put(int i, int id, Salida out) { int o = i * F; out.vertex(a[o], a[o + 1], a[o + 2], (float) a[o + 3], (float) a[o + 4], (float) a[o + 5], id); }
    private void clip(double near) { int m = 0; for (int i = 0; i < n; i++) { int p = i * F, q = (i + 1) % n * F; double s = a[p + 2] - near, t = a[q + 2] - near; if (s >= 0) copy(p, m++); if (s >= 0 != t >= 0) lerp(p, q, s / (s - t), m++); } swap(m); }
    private void side(double c, double s, double r) { int m = 0; for (int i = 0; i < n; i++) { int p = i * F, q = (i + 1) % n * F; double u = r - a[p] * c - a[p + 1] * s, t = r - a[q] * c - a[q + 1] * s; if (u >= 0) copy(p, m++); if (u >= 0 != t >= 0) lerp(p, q, u / (u - t), m++); } swap(m); }
    private void copy(int p, int m) { System.arraycopy(a, p, b, m * F, F); }
    private void lerp(int p, int q, double t, int m) { for (int k = 0; k < F; k++) b[m * F + k] = a[p + k] + (a[q + k] - a[p + k]) * t; }
    private void swap(int m) { double[] t = a; a = b; b = t; n = m; }

    /** Un telon a una profundidad dada que tapa todo el circulo, en anillos. color recibe la direccion de la mirada en ejes del portal. */
    public interface Telon { int color(double x, double y, double z); }
    public void backdrop(double depth, Telon color, SalidaTelon out) { if (none) return;
        double s = slab(depth), k = all ? 1 : (dist + s) / dist, r = all ? 6 : radius * 1.02; int parts = 24, rings = 5;
        for (int i = 0; i < rings; i++) for (int j = 0; j < parts; j++) { corner(r * i / rings, j, parts, s, k, color, out); corner(r * (i + 1) / rings, j, parts, s, k, color, out); corner(r * (i + 1) / rings, j + 1, parts, s, k, color, out); corner(r * i / rings, j + 1, parts, s, k, color, out); }
    }
    public interface SalidaTelon { void vertex(double x, double y, double z, int color); }
    private void corner(double r, int j, int parts, double s, double k, Telon color, SalidaTelon out) {
        double t = Math.PI * 2 * j / parts, cx = all ? ex : 0, cy = all ? ey : 0, u = cx + Math.cos(t) * r, v = cy + Math.sin(t) * r, x = ex + (u - ex) * k, y = ey + (v - ey) * k, dx = x - ex, dy = y - ey, dz = dist + s; double l = Math.sqrt(dx * dx + dy * dy + dz * dz); out.vertex(x, y, -s * sign, color.color(dx / l, dy / l, -dz * sign / l));
    }
}
