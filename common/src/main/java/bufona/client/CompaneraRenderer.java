package bufona.client;

import bufona.Bufona;
import bufona.Companera;
import bufona.core.Animo;
import bufona.core.Cuerpo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/** Dobla la malla con los huesos de la pose y la dibuja. */
public class CompaneraRenderer extends EntityRenderer<Companera, EstadoCompanera> {
    private static final RenderType PIEL = RenderTypes.entityCutoutCull(Bufona.id("textures/entity/companera.png")); private static Cuerpo cuerpo, lejos; private static float[] puntos, normales;
    public CompaneraRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = .55F; cuerpo(); }
    private static synchronized Cuerpo cuerpo() {
        if (cuerpo == null) try (InputStream e = CompaneraRenderer.class.getResourceAsStream("/assets/amiga_bufona/malla/companera.bin"); InputStream f = CompaneraRenderer.class.getResourceAsStream("/assets/amiga_bufona/malla/companera_lejos.bin")) { lejos = new Cuerpo(f); cuerpo = new Cuerpo(e); puntos = new float[cuerpo.puntos * 3]; normales = new float[cuerpo.puntos * 3]; } catch (IOException x) { throw new IllegalStateException("falta el modelo de la companera", x); }
        return cuerpo;
    }
    @Override public EstadoCompanera createRenderState() { return new EstadoCompanera(); }
    /** El gorro, los brazos arriba y los brincos salen del cuerpo. */
    @Override protected AABB getBoundingBoxForCulling(Companera e, float pt) { return super.getBoundingBoxForCulling(e, pt).inflate(1, 1.3, 1); }
    @Override public void extractRenderState(Companera e, EstadoCompanera s, float pt) {
        super.extractRenderState(e, s, pt); Animo.Datos d = s.d = new Animo.Datos(); d.edad = e.tickCount + pt; d.paso = e.walkAnimation.position(pt); d.vel = e.walkAnimation.speed(pt); d.modo = e.modoVisto; d.sentada = Mth.lerp(pt, e.sientaO, e.sienta); d.tiempo = e.tiempo + pt; d.golpe = e.getSwingAnimation(pt); d.saludo = e.saludo < 0 ? -1 : e.saludo + pt; d.agacha = Mth.lerp(pt, e.agachaO, e.agacha); d.salto = e.salto; d.aire = Mth.lerp(pt, e.aireO, e.aire);
        float c = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot); s.cuerpo = d.modo == 0 ? c : Mth.rotLerp(Math.clamp(d.sentada * 2, 0, 1), c, e.giro()); d.giro = Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - s.cuerpo); d.mira = e.getXRot(pt);
    }
    @Override public void submit(EstadoCompanera s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) {
        super.submit(s, p, out, c); Cuerpo b = cuerpo(); if (s.distanceToCameraSq > 26 * 26) b = lejos; // de lejos, menos detalle
        final Cuerpo z = b; float[] h = Animo.pose(s.d).huesos(b); int luz = s.lightCoords; float baja = 1 - Math.clamp(s.d.sentada, 0, 1);
        p.pushPose(); p.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-s.cuerpo)).scale(Cuerpo.ESCALA).translate(0, -Cuerpo.SUELO * baja, 0)); out.submitCustomGeometry(p, PIEL, (q, v) -> puntos(z, h, q, v, luz)); p.popPose();
    }
    private static synchronized void puntos(Cuerpo b, float[] h, PoseStack.Pose pose, VertexConsumer out, int luz) {
        b.doblar(h, puntos, normales); Matrix4f m = pose.pose(); float e = 1 / Cuerpo.ESCALA, m00 = m.m00(), m10 = m.m10(), m20 = m.m20(), m30 = m.m30(), m01 = m.m01(), m11 = m.m11(), m21 = m.m21(), m31 = m.m31(), m02 = m.m02(), m12 = m.m12(), m22 = m.m22(), m32 = m.m32();
        for (char i : b.q) {
            int a = i * 3; float x = puntos[a], y = puntos[a + 1], z = puntos[a + 2], r = normales[a], s = normales[a + 1], t = normales[a + 2], l = e / Math.max(1e-6F, (float) Math.sqrt(r * r + s * s + t * t));
            out.addVertex(m00 * x + m10 * y + m20 * z + m30, m01 * x + m11 * y + m21 * z + m31, m02 * x + m12 * y + m22 * z + m32, 0xFF000000 | b.color[i], b.u[i * 2], b.u[i * 2 + 1], OverlayTexture.NO_OVERLAY, luz, (m00 * r + m10 * s + m20 * t) * l, (m01 * r + m11 * s + m21 * t) * l, (m02 * r + m12 * s + m22 * t) * l);
        }
    }
}
