package portales;

import net.minecraft.world.phys.Vec3;

/** Donde esta un portal y para donde mira, en cualquier direccion: r es su derecha, u su arriba y n su frente. */
public final class Marco {
    public final double cx, cy, cz; public final Vec3 r, u, n;
    public Marco(double cx, double cy, double cz, float yaw, float pitch) {
        this.cx = cx; this.cy = cy; this.cz = cz; this.yaw = yaw; this.pitch = pitch; double a = Math.toRadians(yaw), b = Math.toRadians(pitch), s = Math.sin(a), c = Math.cos(a), t = Math.sin(b), k = Math.cos(b);
        r = new Vec3(c, 0, s); u = new Vec3(-s * t, k, c * t); n = new Vec3(-s * k, -t, c * k);
    }
    /** Del mundo a los ejes del portal. */ public Vec3 local(Vec3 p) { return localDir(new Vec3(p.x - cx, p.y - cy, p.z - cz)); }
    public Vec3 localDir(Vec3 v) { return new Vec3(v.dot(r), v.dot(u), v.dot(n)); }
    public Vec3 world(Vec3 v) { return worldDir(v).add(cx, cy, cz); }
    public Vec3 worldDir(Vec3 v) { return new Vec3(r.x * v.x + u.x * v.y + n.x * v.z, r.y * v.x + u.y * v.y + n.y * v.z, r.z * v.x + u.z * v.y + n.z * v.z); }
    /** Media vuelta: pasar de los ejes de un portal a los del otro. */ public static Vec3 flip(Vec3 v) { return new Vec3(-v.x, v.y, -v.z); }
    private float yaw, pitch;
    /** El mismo portal visto desde atras. */ public Marco back() { return new Marco(cx, cy, cz, yaw + 180, -pitch); }
    /** Mas acostado que parado. */ public boolean flat() { return Math.abs(n.y) > .75; }
}
