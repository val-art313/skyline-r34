package arena.mixin;

import arena.Arena;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.player.Player;

/** Ni lo arrastra el agua. */
@Mixin(Player.class)
abstract class CorrienteMixin { @Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true) private void arena$corriente(CallbackInfoReturnable<Boolean> ci) { if (Arena.fijo(this)) ci.setReturnValue(false); } }
