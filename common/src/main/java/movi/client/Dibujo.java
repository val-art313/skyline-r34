package movi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import movi.core.Doblez;
import movi.core.Pose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Dibuja las cajas dobladas y acomoda las partes del modelo. Sirve igual para la piel, la ropa y la armadura. */
public final class Dibujo {
    private Dibujo() { }
    public static int cajas;
    public static void caja(ModelPart.Cube c, PoseStack.Pose m, VertexConsumer b, int luz, int capa, int color, float a, float j) {
        cajas++; Matrix4f mat = m.pose(); Vector3f n = new Vector3f(), p = new Vector3f(); float[] q = new float[2]; float a1 = j - Doblez.R, b1 = j + Doblez.R;
        for (ModelPart.Polygon g : c.polygons) {
            ModelPart.Vertex[] v = g.vertices(); float lo = 1e9F, hi = -1e9F; for (ModelPart.Vertex w : v) { lo = Math.min(lo, w.y()); hi = Math.max(hi, w.y()); } Vector3fc no = g.normal();
            if (hi - lo < 1e-3F) { cara(v, null, 0, 0, lo, hi, lo > j ? a : 0, no, mat, m, b, luz, capa, color, a, j, n, p, q); continue; }
            float y0 = lo; for (int k = 0; k < 3; k++) { float y1 = k == 0 ? Math.min(hi, a1) : k == 1 ? Math.min(hi, b1) : hi; if (y1 - y0 < 1e-3F) continue; cara(v, v, y0, y1, lo, hi, k == 0 ? 0 : k == 1 ? a / 2 : a, no, mat, m, b, luz, capa, color, a, j, n, p, q); y0 = y1; }
        }
    }
    private static void cara(ModelPart.Vertex[] v, ModelPart.Vertex[] corta, float y0, float y1, float lo, float hi, float giro, Vector3fc no, Matrix4f mat, PoseStack.Pose m, VertexConsumer b, int luz, int capa, int color, float a, float j, Vector3f n, Vector3f p, float[] q) {
        float c = (float) Math.cos(giro), s = (float) Math.sin(giro); n.set(no.x(), no.y() * c - no.z() * s, no.y() * s + no.z() * c); m.transformNormal(n.x, n.y, n.z, n);
        for (ModelPart.Vertex w : v) {
            float y = w.y(), tu = w.u(), tv = w.v(); if (corta != null) { boolean arriba = y < (lo + hi) / 2; y = arriba ? y0 : y1; ModelPart.Vertex o = w; for (ModelPart.Vertex x : v) if (x != w && Math.abs(x.x() - w.x()) < 1e-3F && Math.abs(x.z() - w.z()) < 1e-3F) o = x; float t = (y - w.y()) / (o == w ? 1 : o.y() - w.y()); tu += (o.u() - tu) * t; tv += (o.v() - tv) * t; }
            Doblez.punto(y, w.z(), a, j, q); mat.transformPosition(w.x() / 16, q[0] / 16, q[1] / 16, p); b.addVertex(p.x, p.y, p.z, color, tu, tv, capa, luz, n.x, n.y, n.z);
        }
    }
    /** Lleva lo que esta pegado a la punta (lo que se tiene en la mano). Con muneca en grados. */
    public static void punta(PoseStack s, float a, float j, float largo, float muneca) {
        if (a == 0 && muneca == 0) return; float[] q = new float[2]; Doblez.punto(largo, 0, a, j, q); s.translate(0, q[0] / 16, q[1] / 16); s.rotate(new Quaternionf().rotationX(a + muneca * movi.core.Mat.G)); s.translate(0, -largo / 16, 0);
    }
    private static final float[] DONDE = {0, Doblez.CINTURA, Doblez.CODO, Doblez.CODO, Doblez.RODILLA, Doblez.RODILLA};
    public static void posar(HumanoidModel<?> m, Pose s) {
        ModelPart[] v = {m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg};
        for (int i = 0; i < 6; i++) {
            ModelPart q = v[i]; float[] f = s.p[i]; float w = s.peso, g = i == Pose.BRAZO_D ? w * s.brazoD : i == Pose.BRAZO_I ? w * s.brazoI : w;
            q.x += (f[0] - q.x) * w; q.y += (f[1] - q.y) * w; q.z += (f[2] - q.z) * w; q.xRot = gira(q.xRot, f[3], g); q.yRot = gira(q.yRot, f[4], g); q.zRot = gira(q.zRot, f[5], g); float a = s.sueltas[i] * (1 - w) + f[6] * g; if (i > 0) ((Doblable) (Object) q).movi$dobla(Math.abs(a) < .004F ? 0 : a, DONDE[i]);
        }
    }
    private static float gira(float a, float b, float t) { float d = (b - a) % 6.2831855F; if (d > Math.PI) d -= 6.2831855F; if (d < -Math.PI) d += 6.2831855F; return t >= 1 ? b : a + d * t; }
}
