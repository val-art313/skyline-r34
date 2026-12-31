package pergamino.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pergamino.client.Cliente;

/** Con la colocacion al instante prendida, el clic pone el bloque del plano. Marcando, los clics eligen esquinas. */
@Mixin(Minecraft.class)
abstract class ClicMixin {
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true) private void pergamino$usa(CallbackInfo ci) { if (Cliente.usar((Minecraft) (Object) this)) ci.cancel(); }
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true) private void pergamino$pega(CallbackInfoReturnable<Boolean> ci) { if (Cliente.golpear((Minecraft) (Object) this)) ci.setReturnValue(false); }
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true) private void pergamino$sigue(boolean b, CallbackInfo ci) { if (b && Cliente.marca != null) ci.cancel(); }
}
