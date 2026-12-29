package arena.mixin;

import arena.client.ArenaClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Manejando el samurai, el clic izquierdo pega con el samurai; mirando por el ojo no pega ni rompe nada. */
@Mixin(Minecraft.class)
abstract class AtaqueMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true) private void arena$pega(CallbackInfoReturnable<Boolean> ci) { if (ArenaClient.pega()) ci.setReturnValue(false); }
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true) private void arena$sigue(boolean b, CallbackInfo ci) { if (ArenaClient.ocupado()) ci.cancel(); }
}
