package arena.mixin;

import arena.Arena;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.entity.Entity;

/** Adentro de la bola nada empuja al jugador. */
@Mixin(Entity.class)
abstract class EmpujonMixin { @Inject(method = "push(DDD)V", at = @At("HEAD"), cancellable = true) private void arena$empujon(double x, double y, double z, CallbackInfo ci) { if (Arena.fijo(this)) ci.cancel(); } }
