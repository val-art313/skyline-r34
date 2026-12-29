package ajedrez.mixin;

import ajedrez.client.AjedrezClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mirando el tablero, los clics son para el tablero: el alcance normal no llega a las casillas del fondo. */
@Mixin(Minecraft.class)
abstract class ClicMixin {
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true) private void ajedrez$usa(CallbackInfo ci) { if (AjedrezClient.usar((Minecraft) (Object) this)) ci.cancel(); }
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true) private void ajedrez$pega(CallbackInfoReturnable<Boolean> ci) { if (AjedrezClient.golpear((Minecraft) (Object) this)) ci.setReturnValue(false); }
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true) private void ajedrez$sigue(boolean b, CallbackInfo ci) { if (b && AjedrezClient.sobre((Minecraft) (Object) this)) ci.cancel(); }
}
