package portales.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import org.joml.Matrix4fc;

/** Vertices listos para mandar a la placa de video. */
final class Lote {
    private float[] f = new float[1024 * 8]; private int[] i = new int[1024 * 3]; int n;
    /** El arriba del mundo en los ejes en que estan los vertices: con esa normal el juego no agrega sombra propia. */ private float ux, uy = 1, uz; private boolean up;
    void clear() { n = 0; }
    void up(net.minecraft.world.phys.Vec3 v) { up = true; ux = (float) v.x; uy = (float) v.y; uz = (float) v.z; }
    void add(double x, double y, double z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
        if ((n + 1) * 8 > f.length) { f = Arrays.copyOf(f, f.length * 2); i = Arrays.copyOf(i, i.length * 2); }
        int a = n * 8, b = n * 3; f[a] = (float) x; f[a + 1] = (float) y; f[a + 2] = (float) z; f[a + 3] = u; f[a + 4] = v; f[a + 5] = nx; f[a + 6] = ny; f[a + 7] = nz; i[b] = color; i[b + 1] = overlay; i[b + 2] = light; n++;
    }
    void draw(PoseStack.Pose pose, VertexConsumer out) {
        Matrix4fc m = pose.pose(); int q = n - n % 4;
        for (int k = 0; k < q; k++) { int a = k * 8, b = k * 3; float x = f[a], y = f[a + 1], z = f[a + 2], nx = up ? ux : f[a + 5], ny = up ? uy : f[a + 6], nz = up ? uz : f[a + 7];
            out.addVertex(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), m.m02() * x + m.m12() * y + m.m22() * z + m.m32(), i[b], f[a + 3], f[a + 4], i[b + 1], i[b + 2],
                m.m00() * nx + m.m10() * ny + m.m20() * nz, m.m01() * nx + m.m11() * ny + m.m21() * nz, m.m02() * nx + m.m12() * ny + m.m22() * nz); }
    }
}
