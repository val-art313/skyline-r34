package arsenal.mixin;

import arsenal.cliente.Cliente;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Con la mira, la vista se acerca un poco. */
@Mixin(AbstractClientPlayer.class)
abstract class VistaMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true, require = 0)
    private void arsenal$acerca(boolean primera, float efecto, CallbackInfoReturnable<Float> ci) { if (primera && (Object) this == Minecraft.getInstance().player) ci.setReturnValue(Cliente.acercar(ci.getReturnValue())); }
}
