package agujero.client;

import agujero.Agujero;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Una criatura: puntos pegados a huesos. Cada cuadro se acomodan segun la pose y se dibujan. */
final class Modelo {
    final int huesos; final int[] padre; final float[][] eje; private final int n; private final float[] p, uv, nor; private final int[] hueso; private final float[] peso; private final int[] tri; final float[][][] tomas;
    private Modelo(DataInputStream d) throws IOException {
        huesos = d.readInt(); padre = new int[huesos]; eje = new float[huesos][3]; for (int i = 0; i < huesos; i++) { padre[i] = d.readInt(); for (int j = 0; j < 3; j++) eje[i][j] = d.readFloat(); }
        n = d.readInt(); p = new float[n * 3]; uv = new float[n * 2]; nor = new float[n * 3]; hueso = new int[n * 3]; peso = new float[n * 3]; for (int i = 0; i < n; i++) { for (int j = 0; j < 3; j++) p[i * 3 + j] = d.readFloat(); uv[i * 2] = d.readFloat(); uv[i * 2 + 1] = d.readFloat(); for (int j = 0; j < 3; j++) nor[i * 3 + j] = d.readByte() / 127F; for (int j = 0; j < 3; j++) hueso[i * 3 + j] = d.readUnsignedByte(); for (int j = 0; j < 3; j++) peso[i * 3 + j] = d.readUnsignedByte() / 255F; }
        tri = new int[d.readInt() * 3]; for (int i = 0; i < tri.length; i++) tri[i] = d.readUnsignedShort(); tomas = new float[d.readInt()][][]; for (int i = 0; i < tomas.length; i++) { tomas[i] = new float[d.readInt()][huesos * 12]; for (float[] c : tomas[i]) for (int j = 0; j < c.length; j++) c[j] = d.readFloat(); }
    }
    static Modelo leer(String que) { try (DataInputStream d = new DataInputStream(new BufferedInputStream(Modelo.class.getResourceAsStream("/assets/" + Agujero.ID + "/modelos/" + que + ".bin")))) { return new Modelo(d); } catch (IOException e) { throw new IllegalStateException("No se pudo leer el modelo " + que, e); } }

    /** Una pose armada a mano: giros en grados alrededor de cada articulacion. */
    final class Pose { private final Quaternionf[] g = new Quaternionf[huesos]; private final Vector3f corre = new Vector3f();
        Pose gira(int b, float x, float y, float z) { if (g[b] == null) g[b] = new Quaternionf(); g[b].rotateY((float) Math.toRadians(y)).rotateX((float) Math.toRadians(x)).rotateZ((float) Math.toRadians(z)); return this; }
        Pose giraEn(int b, float ax, float ay, float az, float gr) { if (g[b] == null) g[b] = new Quaternionf(); g[b].rotateAxis((float) Math.toRadians(gr), ax, ay, az); return this; } Pose baja(float y) { corre.y += y; return this; }
        float[] armar() { Matrix4f[] m = new Matrix4f[huesos]; float[] r = new float[huesos * 12]; for (int b = 0; b < huesos; b++) { m[b] = padre[b] < 0 ? new Matrix4f().translation(corre) : new Matrix4f(m[padre[b]]); if (g[b] != null) m[b].translate(eje[b][0], eje[b][1], eje[b][2]).rotate(g[b]).translate(-eje[b][0], -eje[b][1], -eje[b][2]); Matrix4f q = m[b]; float[] v = {q.m00(), q.m10(), q.m20(), q.m30(), q.m01(), q.m11(), q.m21(), q.m31(), q.m02(), q.m12(), q.m22(), q.m32()}; System.arraycopy(v, 0, r, b * 12, 12); } return r; }
    }
    /** Un momento de una toma grabada. */ float[] toma(int t, float cuadro, boolean lazo) { float[][] c = tomas[t]; if (lazo) cuadro = ((cuadro % c.length) + c.length) % c.length; else cuadro = Math.clamp(cuadro, 0, c.length - 1.001F); int i = (int) cuadro; return mezcla(c[i % c.length], c[(i + 1) % c.length], cuadro - i); }
    static float[] mezcla(float[] a, float[] b, float k) { if (k <= 0) return a; if (k >= 1) return b; float[] r = new float[a.length]; for (int i = 0; i < r.length; i++) r[i] = a[i] + (b[i] - a[i]) * k; return r; }

    void dibujar(PoseStack.Pose q, VertexConsumer o, float[] m, int color, int luz, int capa) {
        float[] x = new float[n * 3], y = new float[n * 3]; Vector3f v = new Vector3f(), w = new Vector3f(); Matrix3f nm = new Matrix3f(q.pose());
        for (int i = 0; i < n; i++) { float a = 0, b = 0, c = 0, d = 0, e = 0, f = 0, px = p[i * 3], py = p[i * 3 + 1], pz = p[i * 3 + 2], nx = nor[i * 3], ny = nor[i * 3 + 1], nz = nor[i * 3 + 2];
            for (int j = 0; j < 3; j++) { float k = peso[i * 3 + j]; if (k == 0) continue; int h = hueso[i * 3 + j] * 12; a += k * (m[h] * px + m[h + 1] * py + m[h + 2] * pz + m[h + 3]); b += k * (m[h + 4] * px + m[h + 5] * py + m[h + 6] * pz + m[h + 7]); c += k * (m[h + 8] * px + m[h + 9] * py + m[h + 10] * pz + m[h + 11]); d += k * (m[h] * nx + m[h + 1] * ny + m[h + 2] * nz); e += k * (m[h + 4] * nx + m[h + 5] * ny + m[h + 6] * nz); f += k * (m[h + 8] * nx + m[h + 9] * ny + m[h + 10] * nz); }
            q.pose().transformPosition(a, b, c, v); nm.transform(d, e, f, w); float l = w.length(); if (l > 0) w.div(l); x[i * 3] = v.x; x[i * 3 + 1] = v.y; x[i * 3 + 2] = v.z; y[i * 3] = w.x; y[i * 3 + 1] = w.y; y[i * 3 + 2] = w.z; }
        for (int t = 0; t < tri.length; t += 3) for (int j = 0; j < 4; j++) { int i = tri[t + Math.min(j, 2)]; o.addVertex(x[i * 3], x[i * 3 + 1], x[i * 3 + 2], color, uv[i * 2], uv[i * 2 + 1], capa, luz, y[i * 3], y[i * 3 + 1], y[i * 3 + 2]); }
    }
}
