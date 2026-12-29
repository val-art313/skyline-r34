package arena.mixin;

import arena.Golem;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Con Shift el samurai se deshace y baja al jugador de a poco, en lugar de soltarlo de golpe. */
@Mixin(Player.class)
abstract class BajarseMixin { @Inject(method = "wantsToStopRiding", at = @At("HEAD"), cancellable = true) private void arena$baja(CallbackInfoReturnable<Boolean> ci) { if (((Player) (Object) this).getVehicle() instanceof Golem) ci.setReturnValue(false); } }
