package cuerpovivo.mixin;

import cuerpovivo.CuerpoVivo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Cubierto, el golpe empuja menos. */
@Mixin(LivingEntity.class)
abstract class EmpujeMixin {
    @ModifyVariable(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private double vivo$afirma(double f) { return (Object) this instanceof ServerPlayer p ? CuerpoVivo.empuje(p, f) : f; }
}
