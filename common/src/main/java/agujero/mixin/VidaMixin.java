package agujero.mixin;

import agujero.Diario;
import agujero.Sueno;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class VidaMixin {
    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void agujero$lastima(ServerLevel n, DamageSource s, float f, CallbackInfoReturnable<Boolean> ci) { Diario.ser((LivingEntity) (Object) this); }
    /** Los portales no andan mientras se suenia. */
    @Inject(method = "canUsePortal", at = @At("HEAD"), cancellable = true)
    private void agujero$portal(boolean b, CallbackInfoReturnable<Boolean> ci) { if (Sueno.atrapado((LivingEntity) (Object) this)) ci.setReturnValue(false); }
}
