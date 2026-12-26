package r34.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import r34.R34Entity;

/** Manejando, las manos van en el volante: no se ve el brazo tapando el tablero (igual que al remar un bote). */
@Mixin(LocalPlayer.class)
abstract class LocalPlayerMixin {
    @Inject(method = "isHandsBusy", at = @At("HEAD"), cancellable = true, require = 0)
    private void skyline_r34$volante(CallbackInfoReturnable<Boolean> cir) { if (((LocalPlayer) (Object) this).getVehicle() instanceof R34Entity car && car.isLocalDriver() && Math.abs(car.speed()) > .8f) cir.setReturnValue(true); }
}
