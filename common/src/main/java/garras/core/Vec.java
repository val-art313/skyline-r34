package garras.core;

/** Un punto o una direccion. */
public record Vec(double x, double y, double z) {
    public static final Vec CERO = new Vec(0, 0, 0), ARRIBA = new Vec(0, 1, 0);
    public Vec mas(Vec o) { return new Vec(x + o.x, y + o.y, z + o.z); }
    public Vec mas(double a, double b, double c) { return new Vec(x + a, y + b, z + c); }
    public Vec menos(Vec o) { return new Vec(x - o.x, y - o.y, z - o.z); }
    public Vec por(double k) { return new Vec(x * k, y * k, z * k); }
    public Vec mas(Vec o, double k) { return new Vec(x + o.x * k, y + o.y * k, z + o.z * k); }
    public double punto(Vec o) { return x * o.x + y * o.y + z * o.z; }
    public Vec cruz(Vec o) { return new Vec(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x); }
    public double largo() { return Math.sqrt(x * x + y * y + z * z); }
    public double hasta(Vec o) { double a = x - o.x, b = y - o.y, c = z - o.z; return Math.sqrt(a * a + b * b + c * c); }
    public Vec unidad() { double l = largo(); return l < 1e-9 ? CERO : por(1 / l); }
    public Vec unidad(Vec si) { double l = largo(); return l < 1e-4 ? si : por(1 / l); }
    public Vec hacia(Vec o, double k) { return new Vec(x + (o.x - x) * k, y + (o.y - y) * k, z + (o.z - z) * k); }
    /** Sin la parte que va en la direccion n. */ public Vec sobre(Vec n) { return mas(n, -punto(n)); }
    public Vec tope(double max) { double l = largo(); return l > max ? por(max / l) : this; }
    /** Cualquier direccion perpendicular. */ public Vec costado() { return (Math.abs(y) < .9 ? cruz(ARRIBA) : cruz(new Vec(1, 0, 0))).unidad(); }
    public boolean sano() { return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z); }
}
