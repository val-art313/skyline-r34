package r34.core;

/**
 * Luz de los faros sobre los bloques. Redibuja las caras iluminadas a plena luz con transparencia igual a la iluminancia del haz,
 * asi se ve la textura real del bloque con la forma del haz: corte horizontal en baja, mancha concentrada en alta.
 */
public final class HeadlightMap {
    private static final double K = CarModel.SCALE;
    /** Un quad de bloque en coordenadas locales del bloque. */
    public static final class Face { public final float[] pos = new float[12], uv = new float[8]; public int tint = 0xFFFFFF; public float nx, ny, nz; }
    public interface FaceSink { void face(Face f); }
    public interface World { /** caras visibles (sin las tapadas por vecinos) del bloque. */ void faces(int x, int y, int z, FaceSink out); boolean solid(double x, double y, double z); }
    private static final int S = 12; // x y z u v color(bits) nx ny nz (por vertice) + relleno
    private float[] v = new float[60000]; private int n; private double ox, oy, oz; private final CarSpec c; private final double lx0, ly0, lz0;
    public HeadlightMap(CarSpec spec) { c = spec; lx0 = c.low[0]; ly0 = c.low[1]; lz0 = c.low[2]; }
    /** Faros de trabajo: los de atras del techo, apuntando al apero. */
    private static final double TILT = .34; public static final double[] WORK = {.49, 2.94, 1.23};
    public static HeadlightMap work(CarSpec s) { double c = Math.cos(TILT), n = Math.sin(TILT); return new HeadlightMap(s, WORK[0], WORK[1] * c + WORK[2] * n, WORK[2] * c - WORK[1] * n); }
    private boolean flood; private HeadlightMap(CarSpec s, double x, double y, double z) { flood = true; c = s; lx0 = x; ly0 = y; lz0 = z; }
    /** El mismo vehiculo visto hacia atras y hacia abajo. */
    public static CarFrame rear(CarFrame f, CarFrame o) { o.yaw = f.yaw + (float) Math.PI; o.pitch = (float) TILT - f.pitch; o.roll = -f.roll; o.low = true; o.high = false; o.cx = f.cx; o.cy = f.cy; o.cz = f.cz; return o; }
    public int vertices() { return n / S; }
    public void clear() { n = 0; }

    /** Junta las caras que puede tocar el haz. Llamar cada pocos ticks. */
    public void update(double cx, double cy, double cz, CarFrame f, World w) {
        n = 0; ox = Math.floor(cx); oy = Math.floor(cy); oz = Math.floor(cz); float[] m = CarPainter.carMatrix(f.yaw, f.pitch, f.roll);
        double lx = cx + (m[1] * ly0 + m[2] * lz0) * K, ly = cy + (m[5] * ly0 + m[6] * lz0) * K, lz = cz + (m[9] * ly0 + m[10] * lz0) * K, fx = m[2], fz = m[10], fl = Math.hypot(fx, fz); fx /= fl; fz /= fl;
        int R = flood ? 23 : f.high ? 42 : 30, by = (int) Math.floor(ly); double hw = f.high ? .75 : 1.05;
        int x0 = (int) Math.floor(Math.min(lx, lx + fx * R) - R * (flood ? 1.4 : .5)), x1 = (int) Math.ceil(Math.max(lx, lx + fx * R) + R * (flood ? 1.4 : .5)), z0 = (int) Math.floor(Math.min(lz, lz + fz * R) - R * (flood ? 1.4 : .5)), z1 = (int) Math.ceil(Math.max(lz, lz + fz * R) + R * (flood ? 1.4 : .5));
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            double dx = x + .5 - lx, dz = z + .5 - lz, a = dx * fx + dz * fz, b = Math.abs(dx * fz - dz * fx); if (a < (flood ? -2 : -.9) || a > R || b > (flood ? 5 + a * 1.4 : 2.6 + a * hw)) continue; int up = (int) Math.ceil(2 + a * .2);
            for (int y = by - (flood ? 8 : 5); y <= by + up + 1; y++) { final int X = x, Y = y, Z = z, sub = a < 7 ? 4 : a < 15 ? 3 : 2;
                w.faces(x, y, z, q -> { double qx = 0, qy = 0, qz = 0; for (int k = 0; k < 4; k++) { qx += q.pos[k * 3] * .25; qy += q.pos[k * 3 + 1] * .25; qz += q.pos[k * 3 + 2] * .25; } qx += X; qy += Y; qz += Z;
                    double tx = lx - qx, ty = ly - qy, tz = lz - qz, d = Math.sqrt(tx * tx + ty * ty + tz * tz); if (tx * q.nx + ty * q.ny + tz * q.nz <= -.05 * d) return;
                    int st = (int) (d / .45); for (int k = 1; k < st - 1; k++) { double u = k / (double) st; if (w.solid(lx - tx * u + q.nx * .06, ly - ty * u + q.ny * .06, lz - tz * u + q.nz * .06)) return; }
                    add(q, X, Y, Z, sub, d); }); }
        }
    }
    private void add(Face q, int X, int Y, int Z, int sub, double d) {
        if (n + sub * sub * 4 * S > v.length) { if (v.length > 900000) return; v = java.util.Arrays.copyOf(v, v.length * 2); }
        float off = .004f + .0006f * (float) d;
        for (int i = 0; i < sub; i++) for (int j = 0; j < sub; j++) for (int k = 0; k < 4; k++) { float a = (i + (k == 1 || k == 2 ? 1 : 0)) / (float) sub, b = (j + (k >= 2 ? 1 : 0)) / (float) sub; float w0 = (1 - a) * (1 - b), w1 = a * (1 - b), w2 = a * b, w3 = (1 - a) * b; float[] p = q.pos, t = q.uv;
            v[n] = (float) (X - ox) + p[0] * w0 + p[3] * w1 + p[6] * w2 + p[9] * w3 + q.nx * off; v[n + 1] = (float) (Y - oy) + p[1] * w0 + p[4] * w1 + p[7] * w2 + p[10] * w3 + q.ny * off; v[n + 2] = (float) (Z - oz) + p[2] * w0 + p[5] * w1 + p[8] * w2 + p[11] * w3 + q.nz * off;
            v[n + 3] = t[0] * w0 + t[2] * w1 + t[4] * w2 + t[6] * w3; v[n + 4] = t[1] * w0 + t[3] * w1 + t[5] * w2 + t[7] * w3; v[n + 5] = Float.intBitsToFloat(q.tint & 0x7FFFFF | 0x3F800000); v[n + 6] = (q.tint >> 23 & 1); v[n + 7] = q.nx; v[n + 8] = q.ny; v[n + 9] = q.nz; n += S; }
    }
    static double sm(double a, double b, double x) { double t = (x - a) / (b - a); t = t < 0 ? 0 : t > 1 ? 1 : t; return t * t * (3 - 2 * t); }
    /** Haz ancho de faro de trabajo, sin corte. */
    private static double flood(double x, double y, double z) { if (z < .02) return 0; double h = Math.atan2(x, z), e = Math.atan2(y, Math.hypot(x, z)) + .10; return .11 * sm(25, 11, Math.sqrt(x * x + y * y + z * z)) * Math.exp(-Math.pow(Math.abs(h) / .70, 2.4) - Math.pow(Math.abs(e) / .40, 2.2)); }
    /** Intensidad relativa del haz en la direccion (x izquierda, y arriba, z adelante). */
    public static double beam(double x, double y, double z, boolean low, boolean high) {
        if (z < .02) return 0; double h = Math.atan2(x, z), e = Math.atan2(y, Math.hypot(x, z)), s = 0;
        if (low) { double cut = -.010 + .055 * sm(-.02, -.20, h); s += Math.exp(-Math.pow(Math.abs(h) / .50, 2.2)) * sm(cut + .012, cut - .016, e) * (Math.exp(-Math.pow((e + .03) / .075, 2)) + .22 * Math.exp(e * 5)) + .012 * Math.exp(-h * h * 3) * Math.exp(-e * e * 8); }
        if (high) s += Math.exp(-(h * h) / .045 - (e + .005) * (e + .005) / .008) * 1.7 + .10 * Math.exp(-h * h * 4 - e * e * 14); return s; }

    /** Emite las caras con el haz de este cuadro. (cx,cy,cz) = posicion del auto interpolada. */
    public void emit(double cx, double cy, double cz, CarFrame f, CarPainter.Sink s) {
        if (n == 0) return; float[] m = CarPainter.carMatrix(f.yaw, f.pitch, f.roll); float dx = (float) (ox - cx), dy = (float) (oy - cy), dz = (float) (oz - cz); float[] al = new float[4];
        for (int q = 0; q < n; q += 4 * S) { float mx = 0;
            for (int k = 0; k < 4; k++) { int o = q + k * S; float x = v[o] + dx, y = v[o + 1] + dy, z = v[o + 2] + dz; double lum = 0;
                for (int i = -1; i <= 1; i += 2) { double px = x - (m[0] * lx0 * i + m[1] * ly0 + m[2] * lz0) * K, py = y - (m[4] * lx0 * i + m[5] * ly0 + m[6] * lz0) * K, pz = z - (m[8] * lx0 * i + m[9] * ly0 + m[10] * lz0) * K; double d2 = px * px + py * py + pz * pz, d = Math.sqrt(d2) + 1e-6;
                    double bx = m[0] * px + m[4] * py + m[8] * pz, by = m[1] * px + m[5] * py + m[9] * pz, bz = m[2] * px + m[6] * py + m[10] * pz, b = flood ? flood(bx, by, bz) : beam(bx, by, bz, f.low, f.high); if (b < 1e-4) continue; double nl = Math.max(0, -(px * v[o + 7] + py * v[o + 8] + pz * v[o + 9]) / d); lum += b * 1700 / (d2 + 70) * (nl * .92 + .05); }
                float a = (float) (1 - Math.exp(-lum * 1.15)) * .97f; al[k] = a; mx = Math.max(mx, a); }
            if (mx < .006f) continue;
            for (int k = 0; k < 4; k++) { int o = q + k * S, t = Float.floatToRawIntBits(v[o + 5]) & 0x7FFFFF | (v[o + 6] > .5f ? 0x800000 : 0); int r = t >> 16 & 255, g = (int) ((t >> 8 & 255) * .975f), b = (int) ((t & 255) * .89f); s.vertex(v[o] + dx, v[o + 1] + dy, v[o + 2] + dz, (int) (al[k] * 255) << 24 | r << 16 | g << 8 | b, v[o + 3], v[o + 4], CarFrame.FULL); } }
    }
}
