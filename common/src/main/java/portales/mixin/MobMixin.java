package portales.mixin;

import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import portales.Astral;

/** Minecraft borra los monstruos que quedan lejos de los jugadores; los que rodean al cuerpo se tienen que quedar. */
@Mixin(Mob.class)
abstract class MobMixin {
    @Inject(method = "checkDespawn", at = @At("HEAD"), cancellable = true, require = 0)
    private void portales$quedarse(CallbackInfo ci) { if (Astral.near((Mob) (Object) this)) ci.cancel(); }
}
