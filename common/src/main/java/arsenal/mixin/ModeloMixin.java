package arsenal.mixin;

import arsenal.cliente.Dibujo;
import arsenal.cliente.Lleva;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pone las dos manos en el arma. Va despues de Cuerpo Vivo (por eso la prioridad): respeta como dejo el torso y las piernas. */
@Mixin(value = HumanoidModel.class, priority = 1500)
abstract class ModeloMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void arsenal$pose(HumanoidRenderState s, CallbackInfo ci) { if (s instanceof Lleva l && l.arsenal$porte() != null && s instanceof AvatarRenderState a) Dibujo.posar((HumanoidModel<?>) (Object) this, l.arsenal$porte(), a); }
}
