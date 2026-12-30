package cuerpovivo.mixin;

import cuerpovivo.cliente.Cliente;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sabe para que se mueve la mano, y no deja pegar ni usar cosas mientras se cubre o esta colgado. */
@Mixin(Minecraft.class)
abstract class JuegoMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void vivo$pega(CallbackInfoReturnable<Boolean> ci) { if (Cliente.ocupado()) ci.setReturnValue(false); else Cliente.contexto(Cliente.PEGA); }
    @Inject(method = "startAttack", at = @At("RETURN"))
    private void vivo$pego(CallbackInfoReturnable<Boolean> ci) { Cliente.contexto(Cliente.NADA); }
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void vivo$rompe(boolean b, CallbackInfo ci) {
        if (!b || !Cliente.ocupado()) { Cliente.contexto(Cliente.ROMPE); return; }
        Minecraft m = (Minecraft) (Object) this; if (m.gameMode != null) m.gameMode.stopDestroyBlock(); ci.cancel();
    }
    @Inject(method = "continueAttack", at = @At("RETURN"))
    private void vivo$rompio(boolean b, CallbackInfo ci) { Cliente.contexto(Cliente.NADA); }
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void vivo$usa(CallbackInfo ci) { if (Cliente.ocupado()) ci.cancel(); else Cliente.contexto(Cliente.USA); }
    @Inject(method = "startUseItem", at = @At("RETURN"))
    private void vivo$uso(CallbackInfo ci) { Cliente.contexto(Cliente.NADA); }
}
