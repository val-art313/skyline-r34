package clown.mixin;

import clown.Stand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.player.Player;

/** Ni lo arrastra el agua. */
@Mixin(Player.class)
abstract class CorrienteMixin { @Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true) private void clown$corriente(CallbackInfoReturnable<Boolean> ci) { if (Stand.adentro(this)) ci.setReturnValue(false); } }
