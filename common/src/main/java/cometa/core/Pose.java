package cometa.core;

/**
 * Las poses del jugador arriba de la tabla. Cada una son numeros sueltos, asi se puede pasar de una a otra mezclandolos.
 * Medidas en pixeles del modelo (Y para abajo, los pies en 24) y grados. El cuerpo de costado mira a la derecha y el pie izquierdo va adelante.
 */
public final class Pose {
    static final int GIRO = 0, CADERA_X = 1, CADERA_Z = 2, IZQ = 3 /* x y z del pie */, DER = 6, ALZA = 9, TORSO = 10, CABEZA = 13, BRAZO_D = 16, BRAZO_I = 19, FIJA = 22 /* 1 = la cadera va a la altura ALTURA; 0 = la que den las piernas */, ALTURA = 23;
    public static final int N = 24;
    private Pose() { }
    private static float[] de(float giro, float[] izq, float[] der, float[] torso, float[] cabeza, float[] brazoD, float[] brazoI) { float[] p = new float[N]; p[GIRO] = giro; System.arraycopy(izq, 0, p, IZQ, 3); System.arraycopy(der, 0, p, DER, 3); System.arraycopy(torso, 0, p, TORSO, 3); System.arraycopy(cabeza, 0, p, CABEZA, 3); System.arraycopy(brazoD, 0, p, BRAZO_D, 3); System.arraycopy(brazoI, 0, p, BRAZO_I, 3); return p; }
    private static float[] v(float x, float y, float z) { return new float[]{x, y, z}; }
    private static float[] fija(float[] p, float altura, float x, float z) { p[FIJA] = 1; p[ALTURA] = altura; p[CADERA_X] = x; p[CADERA_Z] = z; return p; }

    static final float[]
        QUIETO = de(38, v(4.2F, 24, -.6F), v(-4.2F, 24, .8F), v(2, 0, 0), v(0, 0, 0), v(4, 0, 9), v(-6, 0, -9)),
        CRUZADO = de(24, v(3.6F, 24, -.8F), v(-3.6F, 24, .8F), v(-3, 0, 0), v(2, 0, 0), v(-54, -38, 0), v(-60, 34, 0)),
        LENTO = de(62, v(5.8F, 24, 0), v(-5.4F, 24, .4F), v(9, 0, 5), v(0, 0, 0), v(-6, 0, 34), v(-12, 0, -38)),
        RAPIDO = de(78, v(8.6F, 24, -.4F), v(-7.4F, 24, .8F), v(24, 0, 20), v(0, 0, 0), v(18, 0, 78), v(-28, 0, -58)),
        TURBO = de(82, v(9.4F, 24, -.4F), v(-8.4F, 24, 1), v(36, 0, 33), v(0, 0, 0), v(34, 0, 62), v(-20, 0, -104)),
        FRENO = de(86, v(8.4F, 24, 0), v(-7.6F, 24, 0), v(12, 0, -24), v(0, 0, 0), v(-30, 0, 62), v(-24, 0, -96)),
        SENTADO = fija(de(90, v(2.6F, 34, -10.5F), v(-2.6F, 33.4F, -10.9F), v(-9, 0, 0), v(0, 0, 0), v(33, 0, 16), v(33, 0, -16)), 22.2F, 0, -3.6F),
        AIRE = de(64, v(6.4F, 24, -1), v(-6, 24, 1), v(6, 0, 0), v(0, 0, 0), v(-14, 0, 128), v(-14, 0, -128)),
        AGACHADO = de(84, v(8.8F, 24, -.5F), v(-8, 24, 1), v(52, 0, 8), v(-14, 0, 0), v(-46, 0, 26), v(-52, 0, -24)),
        TONEL = de(72, v(7.4F, 24, 0), v(-6.6F, 24, .6F), v(20, 0, 8), v(0, 0, 0), v(-66, -34, 0), v(-66, 34, 0)),
        PINO = fija(de(90, v(1.7F, -20, -3), v(-1.7F, -20, 3.4F), v(180, 0, 0), v(-150, 0, 0), v(178, 0, 11), v(178, 0, -11)), 2.6F, 0, 0);

    static float[] mezcla(float[] a, float[] b, float t) { float[] o = new float[N]; for (int k = 0; k < N; k++) o[k] = a[k] + (b[k] - a[k]) * t; return o; }
    static void suma(float[] p, int donde, float x, float y, float z) { p[donde] += x; p[donde + 1] += y; p[donde + 2] += z; }

    /** Sale cabeza, cuerpo, brazo derecho, brazo izquierdo, pierna derecha y pierna izquierda: x, y, z y los tres angulos (radianes) de cada pieza. */
    public static void armar(float[] p, float mirada, float altura, Giro r, float tx, float ty, float tz, float[] o) {
        Giro base = r.por(Giro.y(p[GIRO])); float dy = p[ALZA];
        float cx = p[CADERA_X], cz = p[CADERA_Z], li = largo(p, IZQ, cx + 1.9F, cz), ld = largo(p, DER, cx - 1.9F, cz), cy = 24 - (li + ld) / 2; cy += (p[ALTURA] - cy) * p[FIJA];
        Giro torso = Giro.zyx(p[TORSO], p[TORSO + 1], p[TORSO + 2]); float nx = cx + torso.px(0, -12, 0), ny = cy + torso.py(0, -12, 0), nz = cz + torso.pz(0, -12, 0);
        poner(o, 1, base, nx, ny - dy, nz, tx, ty, tz, base.por(torso));
        for (int l = 0; l < 2; l++) { float s = l == 0 ? -5 : 5; int b = l == 0 ? BRAZO_D : BRAZO_I; poner(o, 2 + l, base, nx + torso.px(s, 2, 0), ny + torso.py(s, 2, 0) - dy, nz + torso.pz(s, 2, 0), tx, ty, tz, base.por(torso).por(Giro.zyx(p[b], p[b + 1], p[b + 2]))); }
        // la cabeza mira adonde mira el jugador, hasta donde da el cuello
        float cuello = Math.max(-88, Math.min(88, envolver(mirada - p[GIRO]))); poner(o, 0, base, nx, ny - dy, nz, tx, ty, tz, base.por(Giro.y(cuello)).por(Giro.zyx(Math.max(-60, Math.min(60, altura)) + p[CABEZA], p[CABEZA + 1], p[CABEZA + 2])));
        for (int l = 0; l < 2; l++) { float s = l == 0 ? -1.9F : 1.9F; int b = l == 0 ? DER : IZQ; float hx = cx + s, x = p[b] - hx, y = p[b + 1] - cy, z = p[b + 2] - cz, n = (float) Math.sqrt(x * x + y * y + z * z); if (n < .01F) n = 1; x /= n; y /= n; z /= n;
            float rx = (float) Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, z)))), rz = (float) Math.toDegrees(Math.atan2(-x, y)); poner(o, 4 + l, base, hx, cy - dy, cz, tx, ty, tz, base.por(Giro.z(rz)).por(Giro.x(rx))); }
    }
    private static float largo(float[] p, int pie, float hx, float hz) { float x = p[pie] - hx, z = p[pie + 2] - hz; return (float) Math.sqrt(Math.max(16, 144 - x * x - z * z)); }
    private static void poner(float[] o, int pieza, Giro r, float x, float y, float z, float tx, float ty, float tz, Giro g) { int k = pieza * 6; y -= 24; /* gira alrededor de los pies */ o[k] = r.px(x, y, z) + tx; o[k + 1] = r.py(x, y, z) + 24 + ty; o[k + 2] = r.pz(x, y, z) + tz; g.angulos(o, k + 3); }
    static float envolver(float g) { g %= 360; return g >= 180 ? g - 360 : g < -180 ? g + 360 : g; }
}
