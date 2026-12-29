package apagon.core;

import static apagon.core.Cuerpo.*;

/** Las posturas de El Inquilino. Angulos en radianes; x negativo lleva el hueso para adelante. */
public final class Animo {
    public static final class Datos { public float fase, anda, sienta, caza, golpe, agarra, cabeza, mira; public int semilla; }
    private final float[][] g = new float[HUESOS][3]; private float dx, dy, dz;
    private void suma(int h, float x, float y, float z, float k) { g[h][0] += x * k; g[h][1] += y * k; g[h][2] += z * k; }
    private static float sin(double a) { return (float) Math.sin(a); }

    public static Animo pose(Datos d) {
        Animo a = new Animo(); float s = d.sienta * d.sienta * (3 - 2 * d.sienta), pie = 1 - s, c = d.caza * pie, ag = d.agarra, tr = d.anda * pie, f = d.fase * 1.9F, o = sin(f), q = sin(f + Math.PI / 2);
        // parado: encorvado, brazos colgando, la cabeza torcida
        a.suma(PECHO, .16F, 0, .03F * sin(d.fase * .7), pie); a.suma(CABEZA, .06F, 0, .20F, pie * (1 - ag)); a.suma(BRAZO_I, 0, 0, -.36F, pie); a.suma(BRAZO_D, 0, 0, .36F, pie); a.suma(ANTE_I, -.18F, 0, .10F, pie); a.suma(ANTE_D, -.18F, 0, -.10F, pie);
        // caminar: pasos largos, un hombro caido
        float z = tr * (.55F + .25F * c); a.suma(MUSLO_I, -o, 0, 0, z); a.suma(MUSLO_D, o, 0, 0, z); a.suma(PIERNA_I, Math.max(0, -q) * 1.25F + .08F, 0, 0, z); a.suma(PIERNA_D, Math.max(0, q) * 1.25F + .08F, 0, 0, z); a.suma(PIE_I, .35F * o, 0, 0, z); a.suma(PIE_D, -.35F * o, 0, 0, z);
        a.suma(BRAZO_I, o * .5F, 0, 0, tr * (1 - c)); a.suma(BRAZO_D, -o * .3F, 0, 0, tr * (1 - c)); a.suma(CADERA, 0, .10F * o, .05F * q, tr); a.suma(PECHO, .05F, -.14F * o, -.04F * q, tr); a.suma(CABEZA, 0, .05F * o, .10F * sin(f * .5), tr); a.dy += tr * (Math.abs(q) * .05F - .05F);
        // caza: los brazos para adelante
        a.suma(PECHO, .22F, 0, 0, c); a.suma(CABEZA, -.24F, 0, -.1F, c); a.suma(BRAZO_I, -1.25F + .12F * o, 0, .12F, c); a.suma(BRAZO_D, -1.10F - .12F * o, 0, -.12F, c); a.suma(ANTE_I, -.25F, 0, 0, c); a.suma(ANTE_D, -.35F, 0, 0, c); a.suma(MANO_I, .45F, 0, 0, c); a.suma(MANO_D, .45F, 0, 0, c);
        // sentado en el piso, como un muneco tirado
        a.dy -= .94F * s; a.suma(MUSLO_I, -1.50F, .16F, 0, s); a.suma(MUSLO_D, -1.46F, -.22F, 0, s); a.suma(PIERNA_I, .10F, 0, 0, s); a.suma(PIERNA_D, .16F, 0, 0, s); a.suma(PIE_I, .25F, 0, .15F, s); a.suma(PIE_D, .2F, 0, -.2F, s); a.suma(CADERA, .04F, 0, 0, s); a.suma(PECHO, .14F, 0, .06F, s); a.suma(CABEZA, .34F, .12F, .30F, s);
        a.suma(BRAZO_I, -.10F, 0, -.20F, s); a.suma(BRAZO_D, -.22F, 0, .22F, s); a.suma(ANTE_I, -.55F, 0, .1F, s); a.suma(ANTE_D, -.50F, 0, -.1F, s); a.suma(MANO_I, .3F, 0, 0, s); a.suma(MANO_D, .3F, 0, 0, s);
        // golpear la puerta: un golpe cada 22 ticks
        if (d.golpe > 0) { float t = (d.golpe % 22) / 22, k = t < .12F ? 1 - t / .12F : Math.max(0, (t - .45F) / .55F); a.suma(BRAZO_D, -1.55F - .75F * k, 0, -.25F, pie); a.suma(ANTE_D, -.25F - .7F * k, 0, 0, pie); a.suma(PECHO, .06F - .14F * k, .12F, 0, pie); }
        // agarrar: las dos manos a la cara
        a.suma(BRAZO_I, -1.45F, 0, -.02F, ag); a.suma(BRAZO_D, -1.45F, 0, .02F, ag); a.suma(ANTE_I, -.35F, 0, 0, ag); a.suma(ANTE_D, -.35F, 0, 0, ag); a.suma(PECHO, .18F, 0, 0, ag); a.suma(CABEZA, .12F, .05F * sin(d.fase * 90), .16F * sin(d.fase * 60), ag);
        a.g[CABEZA][1] -= d.cabeza * pie * (1 - ag); a.g[CABEZA][0] += d.mira * pie * (1 - ag); return a;
    }
    /** Matrices de 3x4, una por hueso. */
    public float[] huesos(Cuerpo b) {
        float[] m = new float[HUESOS * 12];
        for (int i = 0; i < HUESOS; i++) {
            float x = g[i][0], y = g[i][1], z = g[i][2], a = sin(x), A = (float) Math.cos(x), e = sin(y), E = (float) Math.cos(y), f = sin(z), F = (float) Math.cos(z); // Ry * Rx * Rz
            float[] r = {E * F + e * a * f, -E * f + e * a * F, e * A, A * f, A * F, -a, -e * F + E * a * f, e * f + E * a * F, E * A}; float[] v = b.pivote[i], l = new float[12];
            for (int j = 0; j < 3; j++) { for (int k = 0; k < 3; k++) l[j * 4 + k] = r[j * 3 + k]; l[j * 4 + 3] = v[j] - r[j * 3] * v[0] - r[j * 3 + 1] * v[1] - r[j * 3 + 2] * v[2]; } int p = b.padre[i], o = i * 12;
            if (p < 0) { l[3] += dx; l[7] += dy; l[11] += dz; System.arraycopy(l, 0, m, o, 12); continue; } int w = p * 12;
            for (int j = 0; j < 3; j++) for (int k = 0; k < 4; k++) m[o + j * 4 + k] = m[w + j * 4] * l[k] + m[w + j * 4 + 1] * l[4 + k] + m[w + j * 4 + 2] * l[8 + k] + (k == 3 ? m[w + j * 4 + 3] : 0);
        } return m;
    }
}
