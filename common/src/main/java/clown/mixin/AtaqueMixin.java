package clown.mixin;

import clown.client.StandClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Volando con el sombrero no se pega, no se rompe ni se usa nada, como en modo espectador. */
@Mixin(Minecraft.class)
abstract class AtaqueMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true) private void clown$pega(CallbackInfoReturnable<Boolean> ci) { if (StandClient.mirando()) ci.setReturnValue(false); }
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true) private void clown$sigue(boolean b, CallbackInfo ci) { if (StandClient.mirando()) ci.cancel(); }
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true) private void clown$usa(CallbackInfo ci) { if (StandClient.mirando()) ci.cancel(); }
}
