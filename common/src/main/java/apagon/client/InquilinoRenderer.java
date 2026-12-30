package apagon.client;

import apagon.Apagon;
import apagon.Inquilino;
import apagon.core.Animo;
import apagon.core.Cuerpo;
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
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/** Dobla la malla con los huesos de la pose y la dibuja. Los ojos brillan siempre. */
public class InquilinoRenderer extends EntityRenderer<Inquilino, EstadoInquilino> {
    private static final RenderType PIEL = RenderTypes.entityCutout(Apagon.id("textures/entity/inquilino.png")); private static Cuerpo cuerpo; private static float[] puntos, normales;
    public InquilinoRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = .5F; cuerpo(); }
    public static synchronized Cuerpo cuerpo() { if (cuerpo == null) try (InputStream e = InquilinoRenderer.class.getResourceAsStream("/assets/apagon/malla/inquilino.bin")) { cuerpo = new Cuerpo(e); puntos = new float[cuerpo.puntos * 3]; normales = new float[cuerpo.puntos * 3]; } catch (IOException x) { throw new IllegalStateException("falta el modelo del Inquilino", x); } return cuerpo; }
    @Override public EstadoInquilino createRenderState() { return new EstadoInquilino(); }
    @Override protected AABB getBoundingBoxForCulling(Inquilino e, float pt) { return super.getBoundingBoxForCulling(e, pt).inflate(1.1, 1.1, 1.1); }
    @Override public void extractRenderState(Inquilino e, EstadoInquilino s, float pt) {
        super.extractRenderState(e, s, pt); Animo.Datos d = s.d = new Animo.Datos(); d.fase = Mth.lerp(pt, e.faseO, e.fase); d.anda = Mth.lerp(pt, e.andaO, e.anda); d.sienta = Mth.lerp(pt, e.sientaO, e.sienta); d.caza = Mth.lerp(pt, e.cazaO, e.caza); d.golpe = Mth.lerp(pt, e.golpeO, e.golpe); d.agarra = Mth.lerp(pt, e.agarraO, e.agarra);
        s.cuerpo = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot); d.cabeza = (float) Math.toRadians(Math.clamp(Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - s.cuerpo), -65, 65)); d.mira = (float) Math.toRadians(e.getXRot(pt)) * .7F;
    }
    @Override public void submit(EstadoInquilino s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) {
        super.submit(s, p, out, c); Cuerpo b = cuerpo(); float[] h = Animo.pose(s.d).huesos(b); int luz = s.d.agarra > .1F ? LightCoordsUtil.pack(13, 0) : s.lightCoords; p.pushPose(); p.mulPose(new Matrix4f().rotateY((float) Math.toRadians(-s.cuerpo))); out.submitCustomGeometry(p, PIEL, (q, v) -> puntos(b, h, q, v, luz)); p.popPose();
    }
    private static synchronized void puntos(Cuerpo b, float[] h, PoseStack.Pose pose, VertexConsumer out, int luz) {
        b.doblar(h, puntos, normales); Matrix4f m = new Matrix4f(pose.pose()); float m00 = m.m00(), m10 = m.m10(), m20 = m.m20(), m30 = m.m30(), m01 = m.m01(), m11 = m.m11(), m21 = m.m21(), m31 = m.m31(), m02 = m.m02(), m12 = m.m12(), m22 = m.m22(), m32 = m.m32();
        for (char i : b.q) {
            int a = i * 3; float x = puntos[a], y = puntos[a + 1], z = puntos[a + 2], r = normales[a], s = normales[a + 1], t = normales[a + 2], l = 1 / Math.max(1e-6F, (float) Math.sqrt(r * r + s * s + t * t));
            out.addVertex(m00 * x + m10 * y + m20 * z + m30, m01 * x + m11 * y + m21 * z + m31, m02 * x + m12 * y + m22 * z + m32, -1, b.u[i * 2], b.u[i * 2 + 1], OverlayTexture.NO_OVERLAY, b.brilla[i] ? LightCoordsUtil.FULL_BRIGHT : luz, (m00 * r + m10 * s + m20 * t) * l, (m01 * r + m11 * s + m21 * t) * l, (m02 * r + m12 * s + m22 * t) * l);
        }
    }
}
