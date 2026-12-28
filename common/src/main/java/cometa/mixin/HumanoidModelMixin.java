package cometa.mixin;

import cometa.client.EstadoCometa;
import cometa.client.Extra;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pone la pose del mod despues de la del juego. La armadura usa el mismo modelo, asi que acompania sola. */
@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void cometa$pose(HumanoidRenderState s, CallbackInfo ci) { if (s instanceof EstadoCometa e) { Extra x = e.cometa$extra(); if (x != null) x.aplicar((HumanoidModel<?>) (Object) this); } }
}
