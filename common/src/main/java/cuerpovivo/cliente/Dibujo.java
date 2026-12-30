package cuerpovivo.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import cuerpovivo.nucleo.Giro;
import cuerpovivo.nucleo.Pose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Pone la pose en el modelo y dibuja las partes dobladas. Sirve igual para la piel, la ropa y la armadura. */
public final class Dibujo {
    /** Cuantas veces se puso, y cuantas cajas dobladas se dibujaron (lo mira la prueba). */
    public static int veces, dobladas;
    private Dibujo() { }

    /** Donde el mod no manda del todo (arco, ballesta, elytra) mezcla con lo que hace el juego. */
    public static void posar(HumanoidModel<?> m, Pose s) {
        veces++; ModelPart[] v = {m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg}; Giro a = new Giro(), b = new Giro(); float[] e = new float[3];
        for (int i = 0; i < 6; i++) {
            ModelPart p = v[i]; float w = s.peso, g = i == Pose.BRAZO_D ? w * s.brazo[0] : i == Pose.BRAZO_I ? w * s.brazo[1] : w; float[] l = s.lugar[i];
            p.x += (l[0] - p.x) * w; p.y += (l[1] - p.y) * w; p.z += (l[2] - p.z) * w;
            if (g > .001F) { if (g > .999F) s.giro[i].angulos(e); else { a.euler(p.xRot, p.yRot, p.zRot); b.entre(a, s.giro[i], g).angulos(e); } p.xRot = e[0]; p.yRot = e[1]; p.zRot = e[2]; }
            Doblable d = (Doblable) (Object) p; float q = s.dobla[i] * g; d.vivo$doblar(Math.abs(q) < .01F ? 0 : q, Pose.donde(i)); d.vivo$ocultar(s.oculta[i]);
        }
    }

    /** Una caja cortada en diagonal por la articulacion: dos mitades rectas con un quiebre marcado. */
    public static void caja(ModelPart.Cube c, PoseStack.Pose base, VertexConsumer b, int luz, int capa, int color, float a, float j) {
        dobladas++; Matrix4f m = base.pose(); Vector3f p = new Vector3f(); float[] q = new float[3];
        for (ModelPart.Polygon f : c.polygons) {
            ModelPart.Vertex[] v = f.vertices(); float lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
            for (ModelPart.Vertex w : v) { lo = Math.min(lo, w.y()); hi = Math.max(hi, w.y()); }
            if (hi <= j + .01F) cara(v, lo, hi, 0, f.normal(), base, m, b, luz, capa, color, a, j, p, q);
            else if (lo >= j - .01F) cara(v, lo, hi, 3, f.normal(), base, m, b, luz, capa, color, a, j, p, q);
            else { cara(v, lo, hi, 1, f.normal(), base, m, b, luz, capa, color, a, j, p, q); cara(v, lo, hi, 2, f.normal(), base, m, b, luz, capa, color, a, j, p, q); }
        }
    }
    /** que: 0 entera arriba, 1 el pedazo de arriba, 2 el pedazo de abajo, 3 entera abajo. */
    private static void cara(ModelPart.Vertex[] v, float lo, float hi, int que, Vector3fc n, PoseStack.Pose base, Matrix4f m, VertexConsumer b, int luz, int capa, int color, float a, float j, Vector3f p, float[] q) {
        float ny = n.y(), nz = n.z(); if (que > 1) { float c = Giro.cos(a), s = Giro.sin(a); ny = n.y() * c - n.z() * s; nz = n.y() * s + n.z() * c; }
        base.transformNormal(n.x(), ny, nz, p); float x1 = p.x, y1 = p.y, z1 = p.z, corte = (j - lo) / (hi - lo);
        for (ModelPart.Vertex w : v) {
            float y = w.y(), tu = w.u(), tv = w.v(); q[1] = y; q[2] = w.z(); boolean arriba = y < (lo + hi) / 2;
            if ((que == 1 || que == 2) && arriba == (que == 2)) { // este vertice va en el corte: toma la textura de esa altura
                float t = arriba ? corte : 1 - corte; q[1] = Giro.limitar(Pose.corte(j, a, w.z()), lo + .05F, hi - .05F);
                for (ModelPart.Vertex o : v) if (Math.abs(o.y() - y) > 1e-3F && Math.abs(o.x() - w.x()) < 1e-3F && Math.abs(o.z() - w.z()) < 1e-3F) { tu += (o.u() - tu) * t; tv += (o.v() - tv) * t; break; }
            } else if (que > 1) Pose.abajo(y, w.z(), j, a, q);
            m.transformPosition(w.x() / 16, q[1] / 16, q[2] / 16, p); b.addVertex(p.x, p.y, p.z, color, tu, tv, capa, luz, x1, y1, z1);
        }
    }

    /** Lleva algo pegado a la parte, a la altura y, al lugar donde quedo despues de doblarla. */
    public static void seguir(PoseStack s, float a, float j, float y) { if (a == 0 || y <= j) return; s.translate(0, j / 16, 0); s.rotate(new Quaternionf().rotationX(a)); s.translate(0, -j / 16, 0); }
    /** Lo que se lleva en la mano sigue al antebrazo, y la muneca lo gira. */
    public static void mano(PoseStack s, float a, float muneca) {
        seguir(s, a, Pose.CODO, 9.5F); if (muneca != 0) { s.translate(0, 9.5F / 16, 0); s.rotate(new Quaternionf().rotationX(muneca * Giro.RAD)); s.translate(0, -9.5F / 16, 0); }
    }
}
