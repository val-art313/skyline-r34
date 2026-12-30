package cuerpovivo.mixin;

import cuerpovivo.cliente.Dibujo;
import cuerpovivo.cliente.Llevado;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pone la pose en el modelo: la piel, la ropa y la armadura. */
@Mixin(HumanoidModel.class)
abstract class ModeloMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void vivo$pose(HumanoidRenderState s, CallbackInfo ci) { if (s instanceof Llevado l && l.vivo$activo()) Dibujo.posar((HumanoidModel<?>) (Object) this, l.vivo$pose(), s); }
}
