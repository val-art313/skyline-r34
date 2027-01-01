package agujero.client;

import agujero.Agujero;
import agujero.Caida;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Vector3f;

/** El cofre que baja girando y el meteorito prendido fuego. */
public class CaidaRenderer extends EntityRenderer<Caida, EstadoCaida> {
    private static RenderType tipo(String n) { return RenderTypes.entityCutout(Agujero.id("textures/block/" + n + ".png")); } private static RenderType luz(String n) { return RenderTypes.eyes(Agujero.id("textures/entity/" + n + ".png")); }
    private static final RenderType FRENTE = tipo("cofre_frente"), LADO = tipo("cofre_lado"), TAPA = tipo("cofre_tapa"), PIEDRA = tipo("piedra_meteorito"), GRIETAS = luz("grietas"), FUEGO = luz("fuego"), BRILLO = luz("brillo"), RAYO = luz("rayo"); public static int dibujos;
    public CaidaRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0; }
    @Override public EstadoCaida createRenderState() { return new EstadoCaida(); }
    @Override public boolean shouldRender(Caida e, Frustum f, double x, double y, double z, float pt) { return true; } @Override protected boolean affectedByCulling(Caida e) { return false; }
    @Override public void extractRenderState(Caida e, EstadoCaida s, float pt) { super.extractRenderState(e, s, pt); s.edad = e.tickCount + pt; s.tipo = e.tipo(); s.falta = e.falta(s.edad); s.rumbo = e.rumbo(); s.parte = e.parte(s.edad); }
    @Override public void submit(EstadoCaida s, PoseStack p, SubmitNodeCollector out, CameraRenderState c) {
        dibujos++; p.pushPose(); p.translate(s.falta.x, s.falta.y, s.falta.z); Vector3f ojo = new Vector3f((float) (c.pos.x - s.x - s.falta.x), (float) (c.pos.y - s.y - s.falta.y), (float) (c.pos.z - s.z - s.falta.z)); if (s.tipo == Caida.METEORITO) meteorito(s, p, out, ojo); else cofre(s, p, out, ojo); p.popPose();
    }
    private void meteorito(EstadoCaida s, PoseStack p, SubmitNodeCollector out, Vector3f ojo) {
        Vector3f d = new Vector3f((float) s.rumbo.x, (float) s.rumbo.y, (float) s.rumbo.z), cola = new Vector3f(d).mul(-22), media = new Vector3f(d).mul(-11), nariz = new Vector3f(d).mul(2); float t = 1 + .12F * (float) Math.sin(s.edad * 2.3);
        out.submitCustomGeometry(p, FUEGO, (q, v) -> { Cajas.cinta(q, v, nariz, cola, ojo, 3 * t, 2.2F, 0xFFFF7A28); Cajas.cinta(q, v, nariz, media, ojo, 2.1F * t, 1.2F, 0xFFFFC070); }); out.submitCustomGeometry(p, BRILLO, (q, v) -> { Cajas.brillo(q, v, new Vector3f(), ojo, 7.5F * t, 0xFFB04818); Cajas.brillo(q, v, new Vector3f(), ojo, 3.4F * t, 0xFFFFB060); });
        p.pushPose(); p.rotateDegrees(Axis.XP, s.edad * 9); p.rotateDegrees(Axis.ZP, s.edad * 6); p.scale(1.5F, 1.5F, 1.5F); out.submitCustomGeometry(p, PIEDRA, (q, v) -> Cajas.roca(q, v, 0xFFFFD0B0, LightCoordsUtil.FULL_BRIGHT)); out.submitCustomGeometry(p, GRIETAS, (q, v) -> Cajas.roca(q, v, 0xFFFFFFFF, LightCoordsUtil.FULL_BRIGHT)); p.popPose();
    }
    private void cofre(EstadoCaida s, PoseStack p, SubmitNodeCollector out, Vector3f ojo) {
        float r = 1 - s.parte, a = .6F + .4F * (float) Math.sin(s.edad * .3); Vector3f c = new Vector3f(0, .5F, 0); out.submitCustomGeometry(p, RAYO, (q, v) -> Cajas.cinta(q, v, new Vector3f(0, .4F, 0), new Vector3f(0, 26, 0), ojo, .75F, .15F, 0xFFFF9A40)); out.submitCustomGeometry(p, BRILLO, (q, v) -> Cajas.brillo(q, v, c, ojo, 2.1F + .4F * a, 0xFFC05A18));
        p.pushPose(); p.rotateDegrees(Axis.YP, r * r * 900); int l = LightCoordsUtil.FULL_BRIGHT, n = OverlayTexture.NO_OVERLAY; float k = 7 / 16F, h = 14 / 16F; out.submitCustomGeometry(p, TAPA, (q, v) -> Cajas.caja(q, v, -k, 0, -k, k, h, k, 3, 0, 0, 0, -1, l, n)); out.submitCustomGeometry(p, LADO, (q, v) -> Cajas.caja(q, v, -k, 0, -k, k, h, k, 28, 0, 0, 0, -1, l, n)); out.submitCustomGeometry(p, FRENTE, (q, v) -> Cajas.caja(q, v, -k, 0, -k, k, h, k, 32, 0, 0, 0, -1, l, n)); p.popPose();
    }
}
