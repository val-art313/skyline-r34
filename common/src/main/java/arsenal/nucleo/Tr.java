package arsenal.nucleo;

/** Lugar, giro y tamano. No cambia nunca: cada cuenta da uno nuevo. */
public final class Tr {
    public static final Tr NADA = new Tr(0, 0, 0, new Giro(), 1);
    public final float x, y, z, s; public final Giro g;
    public Tr(float x, float y, float z, Giro g, float s) { this.x = x; this.y = y; this.z = z; this.g = g; this.s = s; }
    public static Tr en(float x, float y, float z) { return new Tr(x, y, z, new Giro(), 1); }
    public static Tr giro(float gx, float gy, float gz) { return new Tr(0, 0, 0, new Giro().grados(gx, gy, gz), 1); }
    public static Tr tam(float s) { return new Tr(0, 0, 0, new Giro(), s); }
    /** Primero o, despues this. */
    public Tr por(Tr o) { float[] p = new float[3]; g.girar(o.x * s, o.y * s, o.z * s, p); return new Tr(x + p[0], y + p[1], z + p[2], new Giro().por(g, o.g), s * o.s); }
    public float[] punto(float px, float py, float pz) { float[] p = new float[3]; g.girar(px * s, py * s, pz * s, p); p[0] += x; p[1] += y; p[2] += z; return p; }
    public Tr hacia(Tr o, float t) { return t <= 0 ? this : t >= 1 ? o : new Tr(x + (o.x - x) * t, y + (o.y - y) * t, z + (o.z - z) * t, new Giro().entre(g, o.g, t), s + (o.s - s) * t); }
    public Tr inverso() { Giro i = new Giro().inverso(g); float[] p = new float[3]; float k = 1 / s; i.girar(-x * k, -y * k, -z * k, p); return new Tr(p[0], p[1], p[2], i, k); }
    /** Como en un espejo: para los zurdos. */
    public Tr espejo() { return new Tr(-x, y, z, new Giro().poner(g.x, -g.y, -g.z, g.w), s); }
    public Tr mover(float dx, float dy, float dz) { return new Tr(x + dx, y + dy, z + dz, g, s); }
}
