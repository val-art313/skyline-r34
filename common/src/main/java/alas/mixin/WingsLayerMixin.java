package alas.mixin;

import alas.client.AlasClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Donde el juego dibuja la elytra, van las alas. Vale para jugadores, soportes de armadura y mobs. */
@Mixin(WingsLayer.class)
abstract class WingsLayerMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void alas$dibujar(PoseStack p, SubmitNodeCollector out, int luz, HumanoidRenderState s, float a, float b, CallbackInfo ci) { if (AlasClient.dibujar(p, out, luz, s, ((RenderLayer<?, ?>) (Object) this).getParentModel())) ci.cancel(); }
}
