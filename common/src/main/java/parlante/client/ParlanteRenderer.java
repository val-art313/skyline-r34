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
import org.joml.Matrix4f;
import parlante.ParlanteEntity;
import parlante.Parlantes;

/** Dibuja el parlante apoyado y, arriba, la pantalla flotante con el video o la imagen. */
public class ParlanteRenderer extends EntityRenderer<ParlanteEntity, ParlanteState> {
    static final Identifier TELA = Parlantes.id("textures/parlante/parlante.png"), BLANCO = Parlantes.id("textures/parlante/blanco.png"); /** Para la prueba. */ public static int pantallas;
    public ParlanteRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = .42F; }
    @Override public ParlanteState createRenderState() { return new ParlanteState(); }
    @Override protected AABB getBoundingBoxForCulling(ParlanteEntity e, float pt) { float w = ParlanteClient.tamano(e.getId()); return e.getBoundingBox().inflate(w / 2 + .5, 0, w / 2 + .5).expandTowards(0, w * .5625 + 1.5, 0); }
    @Override protected boolean shouldShowName(ParlanteEntity e, double d) { return d < 24 * 24 && (e.hasCustomName() && super.shouldShowName(e, d) || ParlanteClient.aviso(e.getId()) != null); }
    @Override protected Component getNameTag(ParlanteEntity e) { Component c = ParlanteClient.aviso(e.getId()); return c != null ? c : super.getNameTag(e); }

    @Override public void extractRenderState(ParlanteEntity e, ParlanteState s, float pt) {
        super.extractRenderState(e, s, pt); s.giro = e.getYRot(pt); s.flota = (float) Math.sin((e.tickCount + pt) * .045) * .025F; ParlanteClient.Uno u = ParlanteClient.de(e.getId()); s.imagen = null; if (u == null) return;
        u.dibujar(); s.imagen = u.pantalla.id(); if (s.imagen == null) return; float w = u.estado.pantalla(), h = w * 9 / 16, p = u.pantalla.proporcion(); if (p > 16F / 9) h = w / p; else w = h * p; s.ancho = w; s.alto = h;
    }
    @Override public void submit(ParlanteState s, PoseStack p, SubmitNodeCollector out, CameraRenderState camara) {
        super.submit(s, p, out, camara); p.pushPose(); p.mulPose(new Matrix4f().rotationY((float) Math.toRadians(-s.giro))); int luz = s.lightCoords; out.submitCustomGeometry(p, RenderTypes.entitySolid(TELA), (q, v) -> Lote.parlante().dibujar(q, v, luz, OverlayTexture.NO_OVERLAY));
        if (s.imagen != null) {
            pantallas++; float w = s.ancho / 2, y0 = 1.05F + s.flota, y1 = y0 + s.alto, b = .035F * Math.max(1, s.ancho / 4); int brillo = LightCoordsUtil.FULL_BRIGHT;
            out.submitCustomGeometry(p, RenderTypes.text(BLANCO), (q, v) -> { cara(q, v, -w - b, y0 - b, w + b, y1 + b, -.004F, .004F, 0xFF0B0D12, brillo); });
            out.submitCustomGeometry(p, RenderTypes.text(s.imagen), (q, v) -> cara(q, v, -w, y0, w, y1, .012F, -.012F, -1, brillo));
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
