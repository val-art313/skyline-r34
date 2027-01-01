package agujero.mixin;

import agujero.Sueno;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class MuerteMixin {
    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void agujero$suenia(DamageSource s, CallbackInfo ci) { if (Sueno.muere((ServerPlayer) (Object) this)) ci.cancel(); }
}
