package cometa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import cometa.core.Giro;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** La tabla en la mano de quien va a pie. */
public class CapaTabla extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Giro PARADA = new Giro(1, 0, 0, 0, -1, 0, 0, 0, -1);
    public CapaTabla(RenderLayerParent<AvatarRenderState, PlayerModel> p) { super(p); }
    @Override public void submit(PoseStack p, SubmitNodeCollector out, int luz, AvatarRenderState s, float a, float b) {
        Extra e = ((EstadoCometa) s).cometa$extra(); if (e == null || e.lugar == null || s.isInvisible) return; PlayerModel m = getParentModel(); p.pushPose(); m.root().translateAndRotate(p); m.body.translateAndRotate(p);
        float l = e.izquierda ? -1 : 1; Giro g = e.giro; if (e.izquierda) g = new Giro(g.a, -g.b, -g.c, -g.d, g.e, g.f, -g.g, g.h, g.i); p.translate(e.lugar[0] * l / 16, e.lugar[1] / 16, e.lugar[2] / 16); TablaRenderer.tabla(p, out, g.por(PARADA), 1 / .9375F, luz, .78F + (float) Math.sin(s.ageInTicks * .09F) * .12F); p.popPose();
    }
}
