package cometa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4fc;

/** Vertices listos para mandar a la placa de video. */
final class Lote {
    private float[] f = new float[4096 * 5]; private int[] i = new int[4096 * 2]; int n;
    void add(double x, double y, double z, float u, float v, int color, int luz) {
        if ((n + 1) * 5 > f.length) { f = Arrays.copyOf(f, f.length * 2); i = Arrays.copyOf(i, i.length * 2); }
        int a = n * 5, b = n * 2; f[a] = (float) x; f[a + 1] = (float) y; f[a + 2] = (float) z; f[a + 3] = u; f[a + 4] = v; i[b] = color; i[b + 1] = luz; n++;
    }
    /** Repite cada cuadrado dado vuelta. */
    void dosCaras() { int m = n - n % 4; for (int q = 0; q < m; q += 4) for (int k = 3; k >= 0; k--) { int a = (q + k) * 5, b = (q + k) * 2; add(f[a], f[a + 1], f[a + 2], f[a + 3], f[a + 4], i[b], i[b + 1]); } }
    /** La normal siempre es "para arriba": asi el juego no agrega sombra propia, que ya viene en el reflejo. */
    void draw(PoseStack.Pose pose, VertexConsumer out) {
        Matrix4fc m = pose.pose(); int q = n - n % 4; float nx = m.m10(), ny = m.m11(), nz = m.m12();
        for (int k = 0; k < q; k++) { int a = k * 5, b = k * 2; float x = f[a], y = f[a + 1], z = f[a + 2];
            out.addVertex(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), m.m02() * x + m.m12() * y + m.m22() * z + m.m32(), i[b], f[a + 3], f[a + 4], OverlayTexture.NO_OVERLAY, i[b + 1], nx, ny, nz); }
    }
}
