package taladro.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.joml.Matrix4f;

/** Las piezas del modelo 3D: cuerpo, broca, dos ruedas dentadas y luces. En bloques, con el centro en el eje de la broca y mirando hacia +Z. */
final class Malla {
    static final int CUERPO = 0, BROCA = 1, RUEDA_A = 2, RUEDA_B = 3, LUCES = 4; private static Malla[] piezas; private final float[] v; private final char[] i;
    private Malla(float[] v, char[] i) { this.v = v; this.i = i; }
    static synchronized Malla[] todas() {
        if (piezas == null) try (InputStream e = Malla.class.getResourceAsStream("/assets/taladradora/malla/taladradora.bin"); DataInputStream d = new DataInputStream(new BufferedInputStream(e, 1 << 16))) {
            Malla[] p = new Malla[d.readInt()]; for (int q = 0; q < p.length; q++) { int n = d.readInt(), m = d.readInt(); float[] v = new float[n * 8]; for (int k = 0; k < v.length; k++) v[k] = d.readFloat(); char[] i = new char[m]; for (int k = 0; k < m; k++) i[k] = d.readChar(); p[q] = new Malla(v, i); } piezas = p;
        } catch (IOException x) { throw new IllegalStateException("falta la malla de la taladradora", x); } return piezas;
    }
    void dibujar(PoseStack.Pose pose, Matrix4f propia, VertexConsumer out, int luz, int capa) {
        Matrix4f m = new Matrix4f(pose.pose()).mul(propia); float k = 1 / (float) Math.sqrt(m.m00() * m.m00() + m.m01() * m.m01() + m.m02() * m.m02());
        for (int t = 0; t < i.length; t += 3) for (int c = 0; c < 4; c++) { // el juego pide cuadrados: el ultimo punto se repite
            int a = i[t + Math.min(c, 2)] * 8; float x = v[a], y = v[a + 1], z = v[a + 2], nx = v[a + 5] * k, ny = v[a + 6] * k, nz = v[a + 7] * k;
            out.addVertex(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), m.m02() * x + m.m12() * y + m.m22() * z + m.m32(), -1, v[a + 3], v[a + 4], capa, luz, m.m00() * nx + m.m10() * ny + m.m20() * nz, m.m01() * nx + m.m11() * ny + m.m21() * nz, m.m02() * nx + m.m12() * ny + m.m22() * nz);
        }
    }
}
