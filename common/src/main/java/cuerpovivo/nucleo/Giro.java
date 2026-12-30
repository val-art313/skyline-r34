package cuerpovivo.nucleo;

/** Un cuaternion y las cuentas que hacen falta. No depende del juego: asi se puede probar aparte. */
public final class Giro {
    public static final float RAD = (float) (Math.PI / 180);
    public float x, y, z, w = 1;

    public Giro poner(Giro o) { x = o.x; y = o.y; z = o.z; w = o.w; return this; }
    public Giro poner(float a, float b, float c, float d) { x = a; y = b; z = c; w = d; return this; }
    public Giro nada() { return poner(0, 0, 0, 1); }

    /** Rz * Ry * Rx, el mismo orden que usan las partes del modelo. En radianes. */
    public Giro euler(float rx, float ry, float rz) {
        float cx = cos(rx / 2), sx = sin(rx / 2), cy = cos(ry / 2), sy = sin(ry / 2), cz = cos(rz / 2), sz = sin(rz / 2);
        return poner(sx * cy * cz - cx * sy * sz, cx * sy * cz + sx * cy * sz, cx * cy * sz - sx * sy * cz, cx * cy * cz + sx * sy * sz);
    }
    public Giro grados(float rx, float ry, float rz) { return euler(rx * RAD, ry * RAD, rz * RAD); }

    /** this = a * b (primero gira b y despues a). */
    public Giro por(Giro a, Giro b) {
        return poner(a.w * b.x + a.x * b.w + a.y * b.z - a.z * b.y, a.w * b.y - a.x * b.z + a.y * b.w + a.z * b.x,
                a.w * b.z + a.x * b.y - a.y * b.x + a.z * b.w, a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z);
    }
    public Giro inverso(Giro o) { return poner(-o.x, -o.y, -o.z, o.w); }

    public Giro entre(Giro a, Giro b, float t) {
        if (t <= 0) return poner(a);
        if (t >= 1) return poner(b);
        float d = a.x * b.x + a.y * b.y + a.z * b.z + a.w * b.w, s = d < 0 ? -1 : 1, p, q;
        d = Math.abs(d);
        if (d > .9995F) { p = 1 - t; q = t; } else { float o = (float) Math.acos(d), i = 1 / sin(o); p = sin((1 - t) * o) * i; q = sin(t * o) * i; }
        q *= s;
        poner(a.x * p + b.x * q, a.y * p + b.y * q, a.z * p + b.z * q, a.w * p + b.w * q);
        float l = 1 / (float) Math.sqrt(x * x + y * y + z * z + w * w);
        return poner(x * l, y * l, z * l, w * l);
    }

    /** Gira el punto v (3 numeros) y lo deja en o. Pueden ser el mismo. */
    public void girar(float vx, float vy, float vz, float[] o) {
        float tx = 2 * (y * vz - z * vy), ty = 2 * (z * vx - x * vz), tz = 2 * (x * vy - y * vx);
        o[0] = vx + w * tx + y * tz - z * ty; o[1] = vy + w * ty + z * tx - x * tz; o[2] = vz + w * tz + x * ty - y * tx;
    }

    /** Pasa a los tres angulos de una parte del modelo. */
    public void angulos(float[] o) {
        float s = 2 * (w * y - z * x);
        o[1] = (float) Math.asin(Math.max(-1, Math.min(1, s)));
        if (Math.abs(s) > .99999F) { o[0] = 0; o[2] = (float) Math.atan2(-2 * (x * y - w * z), 1 - 2 * (x * x + z * z)); return; }
        o[0] = (float) Math.atan2(2 * (w * x + y * z), 1 - 2 * (x * x + y * y));
        o[2] = (float) Math.atan2(2 * (w * z + x * y), 1 - 2 * (y * y + z * z));
    }

    /** El giro que lleva los ejes (1,0,0) (0,1,0) (0,0,1) a las columnas a, b, c. */
    public Giro ejes(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz) {
        float t = ax + by + cz, s;
        if (t > 0) { s = (float) Math.sqrt(t + 1) * 2; return poner((bz - cy) / s, (cx - az) / s, (ay - bx) / s, s / 4); }
        if (ax > by && ax > cz) { s = (float) Math.sqrt(1 + ax - by - cz) * 2; return poner(s / 4, (bx + ay) / s, (cx + az) / s, (bz - cy) / s); }
        if (by > cz) { s = (float) Math.sqrt(1 + by - ax - cz) * 2; return poner((bx + ay) / s, s / 4, (cy + bz) / s, (cx - az) / s); }
        s = (float) Math.sqrt(1 + cz - ax - by) * 2; return poner((cx + az) / s, (cy + bz) / s, s / 4, (ay - bx) / s);
    }

    // ---- cuentas sueltas
    public static float sin(float a) { return (float) Math.sin(a); }
    public static float cos(float a) { return (float) Math.cos(a); }
    /** Onda de 0 a 1 vueltas. */
    public static float onda(float vueltas) { return (float) Math.sin(vueltas * Math.PI * 2); }
    public static float mezcla(float a, float b, float t) { return a + (b - a) * t; }
    public static float limitar(float v, float a, float b) { return v < a ? a : v > b ? b : v; }
    public static float suave(float t) { t = limitar(t, 0, 1); return t * t * (3 - 2 * t); }
    public static float suave(float v, float a, float b) { return suave((v - a) / (b - a)); }
    public static float resto(float v) { return v - (float) Math.floor(v); }
    /** Se acerca a la meta siempre igual de rapido, sin importar los cuadros por segundo. rapidez = parte que recorre por tick. */
    public static float seguir(float v, float meta, float rapidez, float dt) { return meta + (v - meta) * (float) Math.pow(1 - rapidez, dt); }
}
