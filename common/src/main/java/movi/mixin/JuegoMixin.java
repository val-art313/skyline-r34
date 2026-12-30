package movi.mixin;

import movi.client.Cliente;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sabe para que se mueve el brazo, y no deja pegar ni usar cosas mientras se cubre o esta colgado. */
@Mixin(Minecraft.class)
abstract class JuegoMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true) private void movi$pega(CallbackInfoReturnable<Boolean> ci) { if (Cliente.ocupado()) ci.setReturnValue(false); else Cliente.contexto(Cliente.PEGA); }
    @Inject(method = "startAttack", at = @At("RETURN")) private void movi$pego(CallbackInfoReturnable<Boolean> ci) { Cliente.contexto(0); }
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true) private void movi$rompe(boolean b, CallbackInfo ci) { if (b && Cliente.ocupado()) { Minecraft m = (Minecraft) (Object) this; if (m.gameMode != null) m.gameMode.stopDestroyBlock(); ci.cancel(); } else Cliente.contexto(Cliente.ROMPE); }
    @Inject(method = "continueAttack", at = @At("RETURN")) private void movi$rompio(boolean b, CallbackInfo ci) { Cliente.contexto(0); }
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true) private void movi$usa(CallbackInfo ci) { if (Cliente.ocupado()) ci.cancel(); else Cliente.contexto(Cliente.USA); }
    @Inject(method = "startUseItem", at = @At("RETURN")) private void movi$uso(CallbackInfo ci) { Cliente.contexto(0); }
}
