package agujero.client;

import agujero.Agujero;
import agujero.Devorado;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/** Una figura larga y negra con grietas de fuego y un agujero en el pecho. */
public class DevoradoRenderer extends EntityRenderer<Devorado, EstadoDevorado> {
    private static final RenderType PIEL = RenderTypes.entityCutout(Agujero.id("textures/entity/devorado.png")), FUEGO = RenderTypes.eyes(Agujero.id("textures/entity/devorado_brillo.png")), PECHO = RenderTypes.eyes(Agujero.id("textures/entity/pecho.png"));
    public DevoradoRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = .5F; }
    @Override public EstadoDevorado createRenderState() { return new EstadoDevorado(); }
    @Override public void extractRenderState(Devorado e, EstadoDevorado s, float pt) { super.extractRenderState(e, s, pt); s.cuerpo = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot); s.cabeza = Math.clamp(Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - s.cuerpo), -70, 70); s.mira = e.getXRot(pt); s.paso = e.walkAnimation.position(pt); s.anda = Math.min(1, e.walkAnimation.speed(pt)); s.edad = e.tickCount + pt; s.muerte = e.deathTime > 0 ? e.deathTime + pt : 0; s.golpe = e.hurtTime > 0 || e.deathTime > 0; s.ataca = e.isAggressive(); }
    private static void parte(PoseStack p, SubmitNodeCollector out, EstadoDevorado s, float x0, float y0, float z0, float x1, float y1, float z1, float u, float v) { int c = OverlayTexture.pack(0, s.golpe), l = s.lightCoords; out.submitCustomGeometry(p, PIEL, (q, o) -> Cajas.caja(q, o, x0, y0, z0, x1, y1, z1, 63, .5F, u, v, -1, l, c)); out.submitCustomGeometry(p, FUEGO, (q, o) -> Cajas.caja(q, o, x0, y0, z0, x1, y1, z1, 63, .5F, u, v, -1, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY)); }
    @Override public void submit(EstadoDevorado s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) {
        super.submit(s, p, out, c); float m = Math.min(1, s.muerte / 20), b = (float) Math.sin(s.edad * .06) * .03F, w = (float) Math.cos(s.paso * .55F) * s.anda, t = (float) Math.toDegrees(Math.sin(s.edad * .9) * .012); p.pushPose(); p.rotateDegrees(Axis.YP, 180 - s.cuerpo); if (m > 0) { p.translate(0, m * 1.6F, 0); p.scale(1 - m, 1 + m * 1.5F, 1 - m); } p.rotateDegrees(Axis.ZP, t);
        for (int i = -1; i < 2; i += 2) { p.pushPose(); p.translate(i * .13F, 1.12F, 0); p.rotateDegrees(Axis.XP, 42 * w * i); parte(p, out, s, -.085F, -1.12F, -.09F, .085F, 0, .09F, i * .2F + .3F, .1F); p.popPose(); }
        p.pushPose(); p.translate(0, 1.1F, 0); p.rotateDegrees(Axis.XP, -(s.ataca ? 14 : 7)); parte(p, out, s, -.24F, 0, -.13F, .24F, .46F, .13F, .15F, .55F); parte(p, out, s, -.3F, .46F, -.15F, .3F, .92F + b, .15F, .4F, .2F); out.submitCustomGeometry(p, PECHO, (q, o) -> Cajas.caja(q, o, -.19F, .5F, -.158F, .19F, .88F, -.157F, 32, 0, 0, 0, -1, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY));
        for (int i = -1; i < 2; i += 2) { p.pushPose(); p.translate(i * .37F, .86F, 0); p.rotateDegrees(Axis.ZP, i * 5); p.rotateDegrees(Axis.XP, s.ataca ? 74 + 8 * (float) Math.sin(s.edad * .25 + i) : -36 * w * i); parte(p, out, s, -.065F, -1.18F, -.07F, .065F, .05F, .07F, .7F + i * .11F, .35F); for (int d = -1; d < 2; d++) parte(p, out, s, d * .045F - .014F, -1.42F, -.02F, d * .045F + .014F, -1.18F, .02F, .5F, .5F); p.popPose(); }
        p.pushPose(); p.translate(0, .94F + b, 0); p.rotateDegrees(Axis.YP, -s.cabeza); p.rotateDegrees(Axis.XP, -s.mira + (s.ataca ? 12 : 4)); parte(p, out, s, -.15F, 0, -.16F, .15F, .42F, .16F, .05F, .8F); out.submitCustomGeometry(p, PECHO, (q, o) -> { Cajas.caja(q, o, -.11F, .21F, -.168F, -.03F, .27F, -.167F, 32, .1F, .45F, .2F, 0xFFFFE0B0, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY); Cajas.caja(q, o, .03F, .21F, -.168F, .11F, .27F, -.167F, 32, .1F, .45F, .2F, 0xFFFFE0B0, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY); }); p.popPose(); p.popPose(); p.popPose();
    }
}
