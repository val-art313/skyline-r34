package arena.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.*;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;

/** Una pieza de los modelos: cuadrados con posicion, normal, textura, color y brillo propio. */
public final class Malla {
    /** Cambia un punto antes de dibujarlo: v[0..2] es el punto; k, el cuadrado. */ public interface Cambio { boolean hacer(int k, float[] v); }
    private static Map<String, Malla> todas; public static int caras; final float[] p, n, u; final int[] c; final byte[] g; final int total;
    private Malla(DataInputStream d) throws IOException { total = d.readInt(); p = new float[total * 3]; n = new float[total * 3]; u = new float[total * 2]; c = new int[total]; g = new byte[total]; for (int k = 0; k < total; k++) { for (int e = 0; e < 3; e++) p[k * 3 + e] = d.readShort() / 6000F; for (int e = 0; e < 3; e++) n[k * 3 + e] = d.readByte() / 127F; for (int e = 0; e < 2; e++) u[k * 2 + e] = d.readShort() / 8000F; c[k] = d.readUnsignedByte() << 16 | d.readUnsignedByte() << 8 | d.readUnsignedByte(); g[k] = d.readByte(); } }
    public static synchronized Malla de(String s) {
        if (todas == null) try (InputStream e = Malla.class.getResourceAsStream("/assets/arenas_vivas/malla/arena.bin"); DataInputStream d = new DataInputStream(new BufferedInputStream(e, 1 << 16))) { Map<String, Malla> m = new HashMap<>(); for (int k = d.readInt(); k > 0; k--) { String q = d.readUTF(); m.put(q, new Malla(d)); } todas = m; } catch (IOException x) { throw new IllegalStateException("faltan los modelos de arena", x); }
        return todas.get(s);
    }
    public void dibujar(PoseStack pose, SubmitNodeCollector out, RenderType t, int luz) { dibujar(pose, out, t, luz, 0xFFFFFF, 1, false, null); }
    /** espejo da vuelta la pieza de izquierda a derecha. */
    public void dibujar(PoseStack pose, SubmitNodeCollector out, RenderType t, int luz, int tinte, float escalaUv, boolean espejo, Cambio f) { dibujar(pose, out, t, luz, tinte, escalaUv, 0, 0, espejo, f); }
    /** El byte de arriba del tinte es la opacidad (0 = entera); du y dv corren la textura. */
    public void dibujar(PoseStack pose, SubmitNodeCollector out, RenderType t, int luz, int tinte, float escalaUv, float du, float dv, boolean espejo, Cambio f) { caras += total / 4; out.submitCustomGeometry(pose, t, (q, v) -> puntos(q, v, luz, tinte, escalaUv, du, dv, espejo, f)); }
    private void puntos(PoseStack.Pose pose, VertexConsumer out, int luz, int tinte, float eu, float du, float dv, boolean espejo, Cambio f) {
        Matrix4f m = new Matrix4f(pose.pose()); Matrix4f nm = m.invert(new Matrix4f()).transpose(); int tr = tinte >> 16 & 255, tg = tinte >> 8 & 255, tb = tinte & 255, al = (tinte >>> 24 == 0 ? 255 : tinte >>> 24) << 24; float[] v = new float[3], w = new float[12];
        for (int k = 0; k < total; k += 4) {
            boolean va = true; for (int e = 0; e < 4 && va; e++) { int a = (k + e) * 3; v[0] = espejo ? -p[a] : p[a]; v[1] = p[a + 1]; v[2] = p[a + 2]; if (f != null) va = f.hacer(k / 4, v); w[e * 3] = v[0]; w[e * 3 + 1] = v[1]; w[e * 3 + 2] = v[2]; } if (!va) continue;
            for (int j = 0; j < 4; j++) {
                int e = espejo ? 3 - j : j, i = k + e, a = i * 3; float x = w[e * 3], y = w[e * 3 + 1], z = w[e * 3 + 2], nx = espejo ? -n[a] : n[a], ny = n[a + 1], nz = n[a + 2], bx = nm.m00() * nx + nm.m10() * ny + nm.m20() * nz, by = nm.m01() * nx + nm.m11() * ny + nm.m21() * nz, bz = nm.m02() * nx + nm.m12() * ny + nm.m22() * nz, l = 1 / Math.max(1e-6F, (float) Math.sqrt(bx * bx + by * by + bz * bz));
                int o = c[i], col = al | (o >> 16 & 255) * tr / 255 << 16 | (o >> 8 & 255) * tg / 255 << 8 | (o & 255) * tb / 255;
                out.addVertex(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), m.m02() * x + m.m12() * y + m.m22() * z + m.m32(), col, u[i * 2] * eu + du, u[i * 2 + 1] * eu + dv, OverlayTexture.NO_OVERLAY, (g[i] & 255) > 110 ? LightCoordsUtil.FULL_BRIGHT : luz, bx * l, by * l, bz * l);
            }
        }
    }
}
