package clown.client;

import clown.Stand;
import clown.core.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;

/** Pasa los modelos ya movidos al juego. */
final class Dibujo {
    static final Identifier RATA = Stand.id("textures/stand/rata.png"), CAJA = Stand.id("textures/stand/caja.png"), OJO = Stand.id("textures/stand/ojo.png"), LUZ = Stand.id("textures/stand/luz.png"), HALO = Stand.id("textures/stand/halo.png");
    private Dibujo() { }
    /** Cada grupo con su textura, y su contorno negro (caras de atras de una copia apenas mas grande). */
    static void grupos(PoseStack p, SubmitNodeCollector out, Modelo.Pose s, Modelo.Cambio c, int luz, String... nombres) {
        Modelo m = s.modelo(); float[] q = m.puntos(s, c); for (String n : nombres) { Identifier t = n.equals("ojo") ? OJO : n.equals("todo") ? CAJA : RATA; caras(p, out, RenderTypes.entityCutout(t), m, m.grupos.get(n), q, luz, -1); char[] b = m.grupos.get(n + "_borde"); if (b != null) caras(p, out, RenderTypes.entityCutoutCull(t), m, b, q, luz, -1); }
    }
    static void caras(PoseStack p, SubmitNodeCollector out, RenderType t, Modelo m, char[] ix, float[] q, int luz, int color) { out.submitCustomGeometry(p, t, (e, v) -> pon(e, v, m, ix, q, luz, color)); }
    private static void pon(PoseStack.Pose e, VertexConsumer out, Modelo o, char[] ix, float[] q, int luz, int color) {
        Matrix4f m = e.pose(), nm = m.invert(new Matrix4f()).transpose(); float[] u = o.u;
        for (int k = 0; k < ix.length; k += 4) {
            int a = ix[k] * 6, b = ix[k + 1] * 6, c = ix[k + 2] * 6; if (q[a] == q[b] && q[a] == q[c] && q[a + 1] == q[b + 1] && q[a + 1] == q[c + 1]) continue;
            for (int j = 0; j < 4; j++) {
                int i = ix[k + j], h = i * 6; float x = q[h], y = q[h + 1], z = q[h + 2], nx = q[h + 3], ny = q[h + 4], nz = q[h + 5], bx = nm.m00() * nx + nm.m10() * ny + nm.m20() * nz, by = nm.m01() * nx + nm.m11() * ny + nm.m21() * nz, bz = nm.m02() * nx + nm.m12() * ny + nm.m22() * nz, l = 1 / Math.max(1e-6F, (float) Math.sqrt(bx * bx + by * by + bz * bz));
                out.addVertex(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), m.m02() * x + m.m12() * y + m.m22() * z + m.m32(), color, u[i * 2], u[i * 2 + 1], OverlayTexture.NO_OVERLAY, luz, bx * l, by * l, bz * l);
            }
        }
    }
    /** La caja armandose o cerrada. */
    static void caja(PoseStack p, SubmitNodeCollector out, float arma, float abre, float tiembla, float edad, int luz) { if (arma > .002F) grupos(p, out, Caja.armada(arma, abre, tiembla, edad), null, luz, Caja.GRUPOS); }
    /** La caja rompiendose. */
    static void rota(PoseStack p, SubmitNodeCollector out, float t, float alto, int luz) { if (t < .995F) grupos(p, out, Caja.rota(t, alto), null, luz, Caja.ROTOS); }
    /** Una espada de luz, con su resplandor. */
    static void luz(PoseStack p, SubmitNodeCollector out, Mat m) {
        Modelo o = Modelo.de("luz"); Modelo.Pose s = o.new Pose().lista(m); float[] q = o.puntos(s, null); int l = LightCoordsUtil.FULL_BRIGHT; caras(p, out, RenderTypes.entityTranslucentEmissive(LUZ), o, o.grupos.get("hoja"), q, l, -1); caras(p, out, RenderTypes.entityCutout(LUZ), o, o.grupos.get("mango"), q, l, -1); caras(p, out, RenderTypes.entityCutout(LUZ), o, o.grupos.get("guarda"), q, l, -1); 
        char[] h = o.grupos.get("halo"); out.order(1).submitCustomGeometry(p, RenderTypes.entityTranslucentEmissive(HALO), (e, v) -> pon(e, v, o, h, q, l, -1));
    }
}
