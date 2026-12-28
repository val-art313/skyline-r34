package r34.core;

/**
 * La sombra apoyada bloque por bloque sobre el piso, como la del resto de las entidades del juego.
 * Antes era una sola lamina pegada al auto: con cualquier inclinacion (acelerar, frenar, doblar) una punta se hundia en el piso y la sombra titilaba.
 */
public final class GroundShadow {
    private static final int R = 9, N = R * 2 + 1; private static final double K = CarModel.SCALE;
    public interface Heights { /** Tapa solida mas alta por debajo de maxY en esa columna; infinito negativo si no hay. */ double height(double x, double z, double maxY); }
    private int bx, bz; private double by; private final double[] top = new double[N * N]; public boolean ready;
    public void update(double cx, double cy, double cz, Heights h) {
        bx = (int) Math.floor(cx); bz = (int) Math.floor(cz); by = cy; ready = true;
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) { int dx = i - R, dz = j - R; top[i * N + j] = dx * dx + dz * dz > (R + .5) * (R + .5) ? Double.NEGATIVE_INFINITY : h.height(bx + dx + .5, bz + dz + .5, cy + 1.15); }
    }
    /** Dibuja un rectangulo de sombra: media anchura q y desde z0 (adelante) hasta z1 (atras), en metros del auto. (px,py,pz) es la posicion de este cuadro. */
    void emit(CarFrame f, double px, double py, double pz, float q, float z0, float z1, float alpha, CarPainter.Sink s) {
        double c = Math.cos(f.yaw), n = Math.sin(f.yaw), far = Math.sqrt(f.cx * f.cx + f.cy * f.cy + f.cz * f.cz) * K, off = .010 + far * .0007; float[] u = new float[4], v = new float[4];
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) { double y = top[i * N + j]; if (y == Double.NEGATIVE_INFINITY || py - y > 3) continue; float mu = 9, Mu = -9, mv = 9, Mv = -9;
            for (int k = 0; k < 4; k++) { double x = (bx + i - R + (k == 1 || k == 2 ? 1 : 0) - px) / K, z = (bz + j - R + (k >= 2 ? 1 : 0) - pz) / K; u[k] = (float) ((c * x - n * z + q) / (2 * q)); v[k] = (float) ((z0 - (n * x + c * z)) / (z0 - z1)); mu = Math.min(mu, u[k]); Mu = Math.max(Mu, u[k]); mv = Math.min(mv, v[k]); Mv = Math.max(Mv, v[k]); }
            if (mu >= 1 || Mu <= 0 || mv >= 1 || Mv <= 0) continue; float a = alpha * (float) Math.min(1, Math.max(0, 1 - (py - y - .3) / 2.2)) * (y > py + .45 ? .5f : 1); if (a < .01f) continue; int col = (int) (a * 255) << 24 | 0xFFFFFF;
            for (int k = 0; k < 4; k++) s.vertex((float) ((bx + i - R + (k == 1 || k == 2 ? 1 : 0) - px) / K), (float) ((y + off - py) / K), (float) ((bz + j - R + (k >= 2 ? 1 : 0) - pz) / K), col, u[k], v[k], f.light); }
    }
}
