package arsenal.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** El arma en las manos del cuerpo. */
public class CapaArma extends RenderLayer<AvatarRenderState, PlayerModel> {
    public CapaArma(RenderLayerParent<AvatarRenderState, PlayerModel> p) { super(p); }
    @Override public void submit(PoseStack p, SubmitNodeCollector out, int luz, AvatarRenderState s, float a, float b) {
        Porte q = ((Lleva) s).arsenal$porte(); if (q == null || q.arma == null || s.isInvisible) return; p.pushPose(); getParentModel().root().translateAndRotate(p); Dibujo.enCuerpo(p, out, q, s, luz); p.popPose();
    }
}
