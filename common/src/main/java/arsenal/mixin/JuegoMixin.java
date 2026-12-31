package arsenal.mixin;

import arsenal.cliente.Cliente;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Con un arma en la mano, el clic izquierdo dispara y el derecho apunta. */
@Mixin(Minecraft.class)
abstract class JuegoMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true) private void arsenal$tira(CallbackInfoReturnable<Boolean> ci) { if (Cliente.gatillo((Minecraft) (Object) this)) ci.setReturnValue(false); }
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true) private void arsenal$sigue(boolean b, CallbackInfo ci) { if (b && Cliente.tapaRomper((Minecraft) (Object) this)) ci.cancel(); }
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true) private void arsenal$apunta(CallbackInfo ci) { if (Cliente.usar((Minecraft) (Object) this)) ci.cancel(); }
}
