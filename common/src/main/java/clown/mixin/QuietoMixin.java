package clown.mixin;

import clown.Stand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adentro de la caja nada mueve al jugador: ni mobs, ni explosiones, ni pistones, ni el mismo. */
@Mixin(Entity.class)
abstract class QuietoMixin {
    @Inject(method = "push(DDD)V", at = @At("HEAD"), cancellable = true) private void clown$empujon(double x, double y, double z, CallbackInfo ci) { if (Stand.adentro(this)) ci.cancel(); }
    @Inject(method = "move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"), cancellable = true) private void clown$mueve(MoverType t, Vec3 v, CallbackInfo ci) { if (Stand.adentro(this)) ci.cancel(); }
}
