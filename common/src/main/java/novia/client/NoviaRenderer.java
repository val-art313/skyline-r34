package novia.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import novia.Amor;
import novia.Novia;
import novia.core.*;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/** Dibuja a Agostina y su globo de texto. */
public class NoviaRenderer extends EntityRenderer<Novia, EstadoNovia> {
    private static final Figura FIGURA; static { try (InputStream e = NoviaRenderer.class.getResourceAsStream("/assets/agostina/agostina.bin")) { if (e == null) throw new IOException("agostina.bin"); FIGURA = new Figura(e); } catch (IOException x) { throw new IllegalStateException("falta la figura de Agostina", x); } }
    private static final RenderType[] PIEL = new RenderType[Novia.ROPAS]; static { for (int i = 0; i < PIEL.length; i++) PIEL[i] = RenderTypes.entityCutout(Amor.id("textures/entity/ropa_" + i + ".png")); }
    private static final RenderType GLOBO = RenderTypes.text(Amor.id("textures/gui/globo.png"));
    public NoviaRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = .5F; }
    @Override public EstadoNovia createRenderState() { return new EstadoNovia(); }
    @Override protected AABB getBoundingBoxForCulling(Novia e, float pt) { return super.getBoundingBoxForCulling(e, pt).inflate(1.5, .6, 1.5).expandTowards(0, 1, 0); }
    @Override public void extractRenderState(Novia e, EstadoNovia s, float pt) {
        super.extractRenderState(e, s, pt); Animo.Datos d = s.d = new Animo.Datos(); s.ropa = Math.floorMod(e.ropa(), Novia.ROPAS); d.edad = e.tickCount + pt; d.paso = e.walkAnimation.position(pt); d.vel = e.walkAnimation.speed(pt); d.aire = Mth.lerp(pt, e.aireO, e.aire); d.sienta = Mth.lerp(pt, e.sientaO, e.sienta); d.mano = Mth.lerp(pt, e.manoO, e.mano);
        d.gesto = e.haciendo; d.t = e.gestoT < 0 ? -1 : e.gestoT + pt; d.habla = e.habla() ? 1 : 0; d.vertical = e.fisica.vertical(pt); d.adelante = e.fisica.adelante(pt); d.costado = e.fisica.costado(pt); d.amortigua = e.fisica.amortigua(pt);
        float c = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot); if (d.sienta > 0) c = Mth.rotLerp(Math.min(1, d.sienta * 2), c, e.giro()); else if (d.mano > 0) c = Mth.rotLerp(d.mano, c, e.getYRot(pt));
        if (d.t >= 0 && d.sienta <= 0 && e.gestoT < e.haciendo.dura) { // de frente a el
            Player j = e.haciendo.pegada() ? e.level().getNearestPlayer(e, 4) : d.vel < .1F ? e.level().getNearestPlayer(e, 9) : null; if (j != null) { Vec3 a = e.getPosition(pt), b = j.getPosition(pt); double x = b.x - a.x, z = b.z - a.z; c = Mth.rotLerp(Math.min(1, Math.min(d.t / 6, (e.haciendo.dura - d.t) / 6)), c, (float) Math.toDegrees(Math.atan2(-x, z))); float h = (float) Math.sqrt(x * x + z * z); d.acerca = Math.clamp((h - (e.haciendo == Gesto.ABRAZO ? 1.02F : .92F)) / Figura.ESCALA, -3, 5); } }
        if (e.haciendo == Gesto.BAILE && d.t >= 0) d.vel *= .15F; s.cuerpo = c; d.giro = Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - c); d.mira = e.getXRot(pt);
        s.frase = List.of(); s.globo = 0; d.agacha = Mth.lerp(pt, e.agachaO, e.agacha); s.alto = Figura.ALTO - 11 * Figura.ESCALA * d.sienta - .55F * d.agacha; if (e.fraseT < e.fraseDura && !e.frase.isEmpty() && !CharlaScreen.abiertaCon(e) && s.distanceToCameraSq < 24 * 24) { float f = e.fraseT + pt; s.globo = Math.clamp(Math.min(f / 5, (e.fraseDura - f) / 7), 0, 1); s.frase = getFont().split(Component.literal(e.frase), 136); s.ancho = 0; for (var l : s.frase) s.ancho = Math.max(s.ancho, getFont().width(l)); }
    }
    private static Mat mat(PoseStack.Pose q) { Matrix4fc m = q.pose(); Mat r = new Mat(); r.a = m.m00(); r.b = m.m10(); r.c = m.m20(); r.x = m.m30(); r.d = m.m01(); r.e = m.m11(); r.f = m.m21(); r.y = m.m31(); r.g = m.m02(); r.h = m.m12(); r.i = m.m22(); r.z = m.m32(); return r; }
    @Override public void submit(EstadoNovia s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) {
        super.submit(s, p, out, c); Pose pose = Animo.pose(s.d); int luz = s.lightCoords; float giro = (float) Math.toRadians(-s.cuerpo);
        out.submitCustomGeometry(p, PIEL[s.ropa], (q, v) -> FIGURA.dibujar((x, y, z, a, b, nx, ny, nz) -> v.addVertex(x, y, z, -1, a, b, OverlayTexture.NO_OVERLAY, luz, nx, ny, nz), mat(q).girar(0, giro, 0), pose, s.ropa)); if (s.globo > .02F && !s.frase.isEmpty()) globo(s, p, out, c);
    }
    /** Arriba de la cabeza, siempre de frente a quien mira. */
    private void globo(EstadoNovia s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) {
        float k = .0165F * (.7F + .3F * s.globo); p.pushPose(); p.translate(0, s.alto + .2F, 0); p.mulPose(new Matrix4f().rotation(c.orientation)); p.scale(k, -k, k); int n = s.frase.size(), a = (int) (255 * s.globo) << 24; float w = s.ancho / 2F + 8, h = n * 10 + 11;
        out.submitCustomGeometry(p, GLOBO, (q, v) -> { nueve(q, v, -w - 1.5F, -h - 1.5F, w + 1.5F, 1.5F, 9, a | 0xE0729E, -.08F); parte(q, v, -7, 0, 7, 11, .5F, 0, 1, 1, a | 0xE0729E, -.07F); nueve(q, v, -w, -h, w, 0, 8, a | 0xFFF8FA, 0); parte(q, v, -5, -1.5F, 5, 8, .5F, 0, 1, 1, a | 0xFFF8FA, .01F); });
        p.translate(0, 0, .3F); if (s.globo > .4F) for (int i = 0; i < n; i++) out.submitText(p, -s.ancho / 2F, -h + 6 + i * 10, s.frase.get(i), false, Font.DisplayMode.NORMAL, LightCoordsUtil.FULL_BRIGHT, 0xFF4A2438, 0, 0); p.popPose();
    }
    /** Un rectangulo de puntas redondeadas: las esquinas no se estiran. */
    private static void nueve(PoseStack.Pose q, VertexConsumer v, float x0, float y0, float x1, float y1, float b, int c, float z) { float[] x = {x0, x0 + b, x1 - b, x1}, y = {y0, y0 + b, y1 - b, y1}, t = {0, .4F, .6F, 1}; for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) parte(q, v, x[i], y[j], x[i + 1], y[j + 1], t[i] / 2, t[j], t[i + 1] / 2, t[j + 1], c, z); }
    private static void parte(PoseStack.Pose q, VertexConsumer v, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int c, float z) { punto(q, v, x0, y0, z, u0, v0, c); punto(q, v, x0, y1, z, u0, v1, c); punto(q, v, x1, y1, z, u1, v1, c); punto(q, v, x1, y0, z, u1, v0, c); }
    private static void punto(PoseStack.Pose q, VertexConsumer v, float x, float y, float z, float a, float b, int c) { v.addVertex(q.pose(), x, y, z).setColor(c).setUv(a, b).setLight(LightCoordsUtil.FULL_BRIGHT); }
}
