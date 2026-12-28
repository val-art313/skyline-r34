package cometa.mixin;

import cometa.client.CometaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sensacion de velocidad: la vista se abre al acelerar. */
@Mixin(AbstractClientPlayer.class)
abstract class VistaMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true, require = 0)
    private void cometa$vista(boolean primera, float efecto, CallbackInfoReturnable<Float> cir) { if ((Object) this == Minecraft.getInstance().player) cir.setReturnValue(CometaClient.vista(cir.getReturnValue(), 1)); }
}
