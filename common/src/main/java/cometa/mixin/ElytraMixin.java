package cometa.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import cometa.client.EstadoCometa;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** La elytra acompania a la espalda. */
@Mixin(WingsLayer.class)
abstract class ElytraMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER))
    private void cometa$espalda(PoseStack p, SubmitNodeCollector out, int luz, HumanoidRenderState s, float a, float b, CallbackInfo ci) { if (s instanceof EstadoCometa e && e.cometa$extra() != null) e.cometa$extra().alCuerpo(p); }
}
