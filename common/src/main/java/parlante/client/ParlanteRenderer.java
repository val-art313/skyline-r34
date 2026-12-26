package parlante.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import parlante.ParlanteEntity;
import parlante.Parlantes;

/** Dibuja el parlante apoyado y, arriba, la pantalla flotante con el video o la imagen. */
public class ParlanteRenderer extends EntityRenderer<ParlanteEntity, ParlanteState> {
    static final Identifier TELA = Parlantes.id("textures/parlante/parlante.png"), BLANCO = Parlantes.id("textures/parlante/blanco.png"); /** Para la prueba. */ public static int pantallas;
    public ParlanteRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = .42F; }
    @Override public ParlanteState createRenderState() { return new ParlanteState(); }
    /** Acomoda la pantalla para este cuadro. Falso si no hay nada para mostrar. */
    private static boolean acomodar(ParlanteClient.Uno u, float pt) {
        Minecraft mc = Minecraft.getInstance(); if (u == null || u.pantalla.id() == null || mc.level == null || !(mc.level.getEntity(u.estado.entidad()) instanceof ParlanteEntity e)) return false;
        float w = u.estado.pantalla(), h = w * 9 / 16, p = u.pantalla.proporcion(); if (p > 16F / 9) h = w / p; else w = h * p; u.ancho = w; u.alto = h; u.vuelo.mover(mc, e.getPosition(pt), e.getYRot(pt), w, h, Opciones.modo, ParlanteClient.turno(u), pt); return true;
    }
    @Override protected AABB getBoundingBoxForCulling(ParlanteEntity e, float pt) {
        if (e.pantallaDe == null) return super.getBoundingBoxForCulling(e, pt); ParlanteClient.Uno u = ParlanteClient.de(e.pantallaDe); if (!acomodar(u, pt)) return super.getBoundingBoxForCulling(e, pt); double r = u.ancho / 2 + .3; return AABB.ofSize(u.vuelo.centro, r * 2, u.alto + .6, r * 2);
    }
    @Override protected float getShadowRadius(ParlanteState s) { return s.pantalla ? 0 : super.getShadowRadius(s); }
    @Override protected boolean shouldShowName(ParlanteEntity e, double d) { return d < 24 * 24 && (e.hasCustomName() && super.shouldShowName(e, d) || ParlanteClient.aviso(e.getId()) != null); }
    @Override protected Component getNameTag(ParlanteEntity e) { Component c = ParlanteClient.aviso(e.getId()); return c != null ? c : super.getNameTag(e); }

    @Override public void extractRenderState(ParlanteEntity e, ParlanteState s, float pt) {
        s.pantalla = e.pantallaDe != null; super.extractRenderState(e, s, pt); s.giro = e.getYRot(pt); s.imagen = null; if (!s.pantalla) return;
        ParlanteClient.Uno u = ParlanteClient.de(e.pantallaDe); if (u == null) return; u.dibujar(); if (!acomodar(u, pt)) return;
        s.imagen = u.pantalla.id(); s.ancho = u.ancho * u.vuelo.escala; s.alto = u.alto * u.vuelo.escala; s.giro = u.vuelo.giro; Vec3 c = u.vuelo.centro; s.dx = (float) (c.x - s.x); s.dy = (float) (c.y - s.y + Math.sin((Minecraft.getInstance().player.tickCount + pt) * .045) * .025 * u.vuelo.escala); s.dz = (float) (c.z - s.z);
    }
    @Override public void submit(ParlanteState s, PoseStack p, SubmitNodeCollector out, CameraRenderState camara) {
        super.submit(s, p, out, camara); p.pushPose(); if (s.pantalla) p.translate(s.dx, s.dy, s.dz); p.mulPose(new Matrix4f().rotationY((float) Math.toRadians(-s.giro))); int luz = s.lightCoords;
        if (!s.pantalla) out.submitCustomGeometry(p, RenderTypes.entitySolid(TELA), (q, v) -> Lote.parlante().dibujar(q, v, luz, OverlayTexture.NO_OVERLAY));
        else if (s.imagen != null) {
            pantallas++; float w = s.ancho / 2, h = s.alto / 2, b = Math.max(.012F, s.ancho * .009F), z = Math.max(.003F, s.ancho * .003F); int brillo = LightCoordsUtil.FULL_BRIGHT;
            out.submitCustomGeometry(p, RenderTypes.text(BLANCO), (q, v) -> cara(q, v, -w - b, -h - b, w + b, h + b, -z / 3, z / 3, 0xFF0B0D12, brillo)); out.submitCustomGeometry(p, RenderTypes.text(s.imagen), (q, v) -> cara(q, v, -w, -h, w, h, z, -z, -1, brillo));
        }
        p.popPose();
    }
    /** Las dos caras: de los dos lados se ve derecho, sin espejar. */
    private static void cara(PoseStack.Pose q, VertexConsumer v, float x0, float y0, float x1, float y1, float adelante, float atras, int c, int l) {
        punto(q, v, x0, y1, adelante, 0, 0, c, l); punto(q, v, x0, y0, adelante, 0, 1, c, l); punto(q, v, x1, y0, adelante, 1, 1, c, l); punto(q, v, x1, y1, adelante, 1, 0, c, l);
        punto(q, v, x1, y1, atras, 0, 0, c, l); punto(q, v, x1, y0, atras, 0, 1, c, l); punto(q, v, x0, y0, atras, 1, 1, c, l); punto(q, v, x0, y1, atras, 1, 0, c, l);
    }
    private static void punto(PoseStack.Pose q, VertexConsumer v, float x, float y, float z, float a, float b, int c, int l) { v.addVertex(q.pose(), x, y, z).setColor(c).setUv(a, b).setLight(l); }
}
