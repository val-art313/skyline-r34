package agujero.mixin;

import agujero.Diario;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class SerMixin {
    @Inject(method = "remove", at = @At("HEAD"))
    private void agujero$murio(Entity.RemovalReason r, CallbackInfo ci) { if (r.shouldDestroy() && !((Entity) (Object) this).level().isClientSide()) Diario.murio((Entity) (Object) this); }
}
