package agujero.mixin;

import agujero.Diario;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
abstract class MundoMixin {
    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void agujero$nace(Entity e, CallbackInfoReturnable<Boolean> ci) { Diario.nace(e); }
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void agujero$sobra(Entity e, CallbackInfo ci) { if (Diario.sobra(e)) { e.discard(); ci.cancel(); } }
}
