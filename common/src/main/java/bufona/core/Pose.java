package bufona.core;

/** Giros de cada hueso, en grados, y donde esta el cuerpo. */
public final class Pose {
    public final float[][] g = new float[Cuerpo.HUESOS][3]; public float x, y, z;
    public Pose de(int h, float gx, float gy, float gz) { g[h][0] = gx; g[h][1] = gy; g[h][2] = gz; return this; }
    public void suma(int h, float gx, float gy, float gz) { g[h][0] += gx; g[h][1] += gy; g[h][2] += gz; }
    /** Mezcla hacia otra pose: t = 1 es la otra. */
    public void hacia(Pose o, float t) { if (t <= 0) return; for (int h = 0; h < g.length; h++) for (int k = 0; k < 3; k++) g[h][k] += (o.g[h][k] - g[h][k]) * t; x += (o.x - x) * t; y += (o.y - y) * t; z += (o.z - z) * t; }

    /** Una matriz de 3x4 por hueso. Cada hueso gira primero en Z, despues en Y y al final en X. */
    public float[] huesos(Cuerpo c) {
        float[] m = new float[Cuerpo.HUESOS * 12];
        for (int h = 0; h < Cuerpo.HUESOS; h++) {
            double ax = Math.toRadians(g[h][0]), ay = Math.toRadians(g[h][1]), az = Math.toRadians(g[h][2]); float cx = (float) Math.cos(ax), sx = (float) Math.sin(ax), cy = (float) Math.cos(ay), sy = (float) Math.sin(ay), cz = (float) Math.cos(az), sz = (float) Math.sin(az);
            float[] r = {cy * cz, -cy * sz, sy, sx * sy * cz + cx * sz, cx * cz - sx * sy * sz, -sx * cy, sx * sz - cx * sy * cz, cx * sy * sz + sx * cz, cx * cy}; float[] v = c.pivote[h]; float[] l = new float[12];
            for (int i = 0; i < 3; i++) { for (int k = 0; k < 3; k++) l[i * 4 + k] = r[i * 3 + k]; l[i * 4 + 3] = v[i] - (r[i * 3] * v[0] + r[i * 3 + 1] * v[1] + r[i * 3 + 2] * v[2]); }
            int o = h * 12, a = c.padre[h] * 12; if (a < 0) { l[3] += x; l[7] += y; l[11] += z; System.arraycopy(l, 0, m, o, 12); continue; }
            for (int i = 0; i < 3; i++) for (int k = 0; k < 4; k++) m[o + i * 4 + k] = m[a + i * 4] * l[k] + m[a + i * 4 + 1] * l[4 + k] + m[a + i * 4 + 2] * l[8 + k] + (k == 3 ? m[a + i * 4 + 3] : 0);
        }
        return m;
    }
}
