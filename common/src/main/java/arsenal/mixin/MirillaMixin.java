package arsenal.mixin;

import arsenal.cliente.Cliente;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Apuntando con la mira del arma, la cruz del juego no hace falta. */
@Mixin(Hud.class)
abstract class MirillaMixin {
    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true, require = 0)
    private void arsenal$cruz(GuiGraphicsExtractor g, CallbackInfo ci) { if (Cliente.sinMirilla()) ci.cancel(); }
}
