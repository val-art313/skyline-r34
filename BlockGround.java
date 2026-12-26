package r34.core;

import java.util.HashMap;

/** Adapta bloques (cajas de colision) al piso que entiende la fisica. Guarda en memoria lo ya consultado durante un tick. */
public final class BlockGround implements CarPhysics.Ground {
    public interface Blocks {
        /** Cajas de colision locales del bloque: x0 y0 z0 x1 y1 z1 por caja; vacio si se puede atravesar. */ double[] boxes(int x, int y, int z);
        /** Agarre 0..1 de la superficie de ese bloque. */ double grip(int x, int y, int z);
    }
    private final Blocks b; private final HashMap<Long, double[]> cache = new HashMap<>(); private final HashMap<Long, Double> grips = new HashMap<>(); private double lastY;
    public BlockGround(Blocks b) { this.b = b; }
    /** Llamar una vez por tick antes de la fisica: los bloques pudieron cambiar. */
    public void begin(double carY) { cache.clear(); grips.clear(); lastY = carY; }
    private static long key(int x, int y, int z) { return ((long) x & 0x3FFFFFF) << 38 | ((long) z & 0x3FFFFFF) << 12 | (y & 0xFFF); }
    private double[] get(int x, int y, int z) { long k = key(x, y, z); double[] r = cache.get(k); if (r == null) { r = b.boxes(x, y, z); cache.put(k, r); } return r; }
    @Override public double height(double x, double z, double maxY) {
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z), top = (int) Math.floor(maxY); double lx = x - bx, lz = z - bz;
        for (int y = top; y >= top - 5; y--) { double[] q = get(bx, y, bz); double best = Double.NEGATIVE_INFINITY; for (int i = 0; i < q.length; i += 6) if (lx >= q[i] && lx <= q[i + 3] && lz >= q[i + 2] && lz <= q[i + 5]) { double h = y + q[i + 4]; if (h <= maxY + 1e-6 && h > best) best = h; } if (best > Double.NEGATIVE_INFINITY) return best; }
        return Double.NEGATIVE_INFINITY; }
    @Override public boolean solid(double x, double y, double z) { int bx = (int) Math.floor(x), by = (int) Math.floor(y), bz = (int) Math.floor(z); if (in(get(bx, by, bz), x - bx, y - by, z - bz)) return true; return in(get(bx, by - 1, bz), x - bx, y - by + 1, z - bz); } // vallas: 1,5 de alto
    private static boolean in(double[] q, double x, double y, double z) { for (int i = 0; i < q.length; i += 6) if (x >= q[i] && x <= q[i + 3] && y > q[i + 1] && y < q[i + 4] && z >= q[i + 2] && z <= q[i + 5]) return true; return false; }
    @Override public double grip(double x, double z) { int bx = (int) Math.floor(x), bz = (int) Math.floor(z); long k = key(bx, 0, bz); Double g = grips.get(k); if (g == null) { double h = height(x, z, lastY + .7); g = h == Double.NEGATIVE_INFINITY ? 1 : b.grip(bx, (int) Math.floor(h - .01), bz); grips.put(k, g); } return g; }
}
