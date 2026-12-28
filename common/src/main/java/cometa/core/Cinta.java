package cometa.core;

/** La estela: recuerda por donde paso la tabla y arma cintas de luz que se afinan y se apagan. */
public final class Cinta {
    public interface Salida { void punto(double x, double y, double z, float u, float v, int argb); }
    private static final int MAX = 46; private static final class Nodo { double x, y, z, lx, ly, lz, ax, ay, az; float f, u; }
    private final Nodo[] n = new Nodo[MAX]; private int cuantos; private float corre; private double largo;
    public Cinta() { for (int k = 0; k < MAX; k++) n[k] = new Nodo(); }
    public void borrar() { cuantos = 0; } public int puntos() { return cuantos; } public double largo() { return largo; }
    /** Un punto por tick: cola de la tabla, su costado (izquierda), su arriba y la fuerza de 0 a 1. */
    public void agregar(double x, double y, double z, double lx, double ly, double lz, double ax, double ay, double az, float f) {
        if (cuantos > 0) { double q = dist(n[0], x, y, z); if (q > 100) cuantos = 0; else corre += (float) Math.sqrt(q); } Nodo m = n[MAX - 1]; System.arraycopy(n, 0, n, 1, MAX - 1); n[0] = m; if (cuantos < MAX) cuantos++; pon(m, x, y, z, lx, ly, lz, ax, ay, az, f);
        // la cola se gasta: cuanto mas despacio, mas corta
        largo = 0; for (int k = 1; k < cuantos; k++) { largo += Math.sqrt(dist(n[k], n[k - 1].x, n[k - 1].y, n[k - 1].z)); n[k].f *= k < 6 ? .985F : .955F; } while (cuantos > 1 && n[cuantos - 1].f < .02F) cuantos--;
    }
    private void pon(Nodo m, double x, double y, double z, double lx, double ly, double lz, double ax, double ay, double az, float f) { m.x = x; m.y = y; m.z = z; m.lx = lx; m.ly = ly; m.lz = lz; m.ax = ax; m.ay = ay; m.az = az; m.f = f; m.u = corre; }
    private static double dist(Nodo a, double x, double y, double z) { x -= a.x; y -= a.y; z -= a.z; return x * x + y * y + z * z; }

    private static final int[][] FUEGO = {{255, 226, 120}, {255, 178, 26}, {255, 134, 4}, {255, 96, 0}, {240, 58, 0}};
    static int color(float t, float a) { t = Math.max(0, Math.min(.9999F, t)) * 4; int k = (int) t; t -= k; int c = Math.max(0, Math.min(255, (int) (a * 255))) << 24; for (int q = 0; q < 3; q++) c |= (int) (FUEGO[k][q] + (FUEGO[k + 1][q] - FUEGO[k][q]) * t) << 16 - q * 8; return c; }

    /**
     * Dibuja con la cola en su lugar de ahora mismo (entre dos ticks). El ojo sirve para que la llama del centro se vea de cualquier lado.
     * Todo sale relativo a (ox, oy, oz).
     */
    public void dibujar(double[] cola, double[] izq, double[] arr, float fuerza, float pt, float reloj, double ex, double ey, double ez, double ox, double oy, double oz, Salida s) {
        if (cuantos < 2) return; int m = cuantos; double[][] p = new double[m + 1][]; float[] f = new float[m + 1], u = new float[m + 1]; double[][] l = new double[m + 1][], a = new double[m + 1][];
        double salto = Math.sqrt(dist(n[0], cola[0], cola[1], cola[2])); p[0] = cola; l[0] = izq; a[0] = arr; f[0] = fuerza; u[0] = n[0].u + (float) salto; for (int k = 0; k < m; k++) { Nodo q = n[k]; p[k + 1] = new double[]{q.x, q.y, q.z}; l[k + 1] = new double[]{q.lx, q.ly, q.lz}; a[k + 1] = new double[]{q.ax, q.ay, q.az}; f[k + 1] = q.f; u[k + 1] = q.u; }
        // el nodo mas nuevo puede haber quedado adelante de la cola interpolada: se saltea
        int desde = 1; while (desde < m && Math.sqrt(dist(n[desde - 1], cola[0], cola[1], cola[2])) < .04) desde++; if (desde > 1) { p[desde - 1] = p[0]; l[desde - 1] = l[0]; a[desde - 1] = a[0]; f[desde - 1] = f[0]; u[desde - 1] = u[0]; } int b = desde - 1, t = m - b; if (t < 1) return; double hecho = 0; double[] d = new double[t + 1]; for (int k = 1; k <= t; k++) { double[] q = p[b + k], w = p[b + k - 1]; d[k] = hecho += Math.sqrt((q[0] - w[0]) * (q[0] - w[0]) + (q[1] - w[1]) * (q[1] - w[1]) + (q[2] - w[2]) * (q[2] - w[2])); } if (hecho < .02) return;
        float tex = reloj * .045F;
        // manto ancho y chato, a lo largo de la tabla
        cinta(p, b, t, d, hecho, f, u, (k, e, o) -> { double an = (.36 + .46 * Math.min(1, e * 2.6)) * (1 - e * .5) * (.55 + .45 * f[b + k]); double[] v = l[b + k]; o[0] = v[0] * an; o[1] = v[1] * an; o[2] = v[2] * an; }, 0, .34F, tex, 1F, .20F, ox, oy, oz, s);
        // aleta vertical: para que de costado tambien se vea
        cinta(p, b, t, d, hecho, f, u, (k, e, o) -> { double an = (.12 + .34 * Math.min(1, e * 2.5)) * (1 - e * .55) * f[b + k]; double[] v = a[b + k]; o[0] = v[0] * an; o[1] = v[1] * an; o[2] = v[2] * an; }, .03, .30F, tex * 1.3F, .85F, .26F, ox, oy, oz, s);
        // nucleo brillante, siempre de frente al ojo
        cinta(p, b, t, d, hecho, f, u, (k, e, o) -> { double[] q = p[b + k], q0 = p[b + Math.max(0, k - 1)], q1 = p[b + Math.min(t, k + 1)]; double x = q0[0] - q1[0], y = q0[1] - q1[1], z = q0[2] - q1[2], vx = ex - q[0], vy = ey - q[1], vz = ez - q[2], cx = y * vz - z * vy, cy = z * vx - x * vz, cz = x * vy - y * vx, r = Math.sqrt(cx * cx + cy * cy + cz * cz); double an = (.17 + .15 * f[b + k]) * (1 - e * .8) / Math.max(1e-6, r); o[0] = cx * an; o[1] = cy * an; o[2] = cz * an; }, 0, .5F, tex * 1.6F, 1F, -.04F, ox, oy, oz, s);
        // dos hilos que salen de las colas y se trenzan
        if (fuerza > .12F || f[Math.min(m, 6)] > .12F) for (int lado = -1; lado <= 1; lado += 2) { int g = lado; double[][] h = new double[m + 1][]; for (int k = 0; k <= t; k++) { double e = d[k] / hecho, w = u[b + k] * .85 - reloj * .05, r = .34 * (1 - e * .75); double cs = Math.cos(w) * g * Math.min(1, d[k] * .22) + g * (1 - Math.min(1, d[k] * .22)), sn = Math.sin(w) * g * Math.min(1, d[k] * .22) * .8; double[] q = p[b + k], v = l[b + k], y = a[b + k]; h[b + k] = new double[]{q[0] + v[0] * cs * r + y[0] * sn * r, q[1] + v[1] * cs * r + y[1] * sn * r, q[2] + v[2] * cs * r + y[2] * sn * r}; }
            cinta(h, b, t, d, hecho, f, u, (k, e, o) -> { double[] q = h[b + k], q0 = h[b + Math.max(0, k - 1)], q1 = h[b + Math.min(t, k + 1)]; double x = q0[0] - q1[0], y = q0[1] - q1[1], z = q0[2] - q1[2], vx = ex - q[0], vy = ey - q[1], vz = ez - q[2], cx = y * vz - z * vy, cy = z * vx - x * vz, cz = x * vy - y * vx, r = Math.sqrt(cx * cx + cy * cy + cz * cz); double an = .075 * (1 - e * .8) / Math.max(1e-6, r); o[0] = cx * an; o[1] = cy * an; o[2] = cz * an; }, 0, .7F, tex * 2, .9F * Math.min(1, fuerza * 1.6F + .2F), .10F, ox, oy, oz, s); }
    }
    private interface Ancho { void de(int k, double e, double[] o); }
    private static void cinta(double[][] p, int b, int t, double[] d, double total, float[] f, float[] u, Ancho an, double baja, float paso, float corre, float alfa, float tono, double ox, double oy, double oz, Salida s) {
        double[] w = new double[3], v = new double[3]; an.de(0, 0, w); for (int k = 0; k < t; k++) { double e0 = d[k] / total, e1 = d[k + 1] / total; an.de(k + 1, e1, v); double[] a = p[b + k], c = p[b + k + 1]; float u0 = u[b + k] * paso * .5F + corre, u1 = u[b + k + 1] * paso * .5F + corre; int c0 = tinte(e0, f[b + k], alfa, tono), c1 = tinte(e1, f[b + k + 1], alfa, tono);
            s.punto(a[0] + w[0] - ox, a[1] + w[1] - baja - oy, a[2] + w[2] - oz, u0, .02F, c0); s.punto(a[0] - w[0] - ox, a[1] - w[1] - baja - oy, a[2] - w[2] - oz, u0, .98F, c0); s.punto(c[0] - v[0] - ox, c[1] - v[1] - baja - oy, c[2] - v[2] - oz, u1, .98F, c1); s.punto(c[0] + v[0] - ox, c[1] + v[1] - baja - oy, c[2] + v[2] - oz, u1, .02F, c1); double[] q = w; w = v; v = q; }
    }
    private static int tinte(double e, float f, float alfa, float tono) { float q = (float) e; return color(tono + q * .95F + (1 - f) * .08F, alfa * Math.min(1, .18F + f * 1.7F) * (float) Math.pow(1 - q, .85) * (float) Math.min(1, .45 + q * 9)); }
}
