package clown.mixin;

import clown.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    /** Adentro de la caja de payaso es imposible recibir danio. */
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true) private void clown$golpe(ServerLevel n, DamageSource s, float a, CallbackInfoReturnable<Boolean> ci) { ServerPlayer p = (ServerPlayer) (Object) this; Nucleo m = ((Portador) p).clown$nucleo(); if (m != null && !m.isRemoved() && m.ataja(p, s)) ci.setReturnValue(false); }
    @Inject(method = "restoreFrom", at = @At("TAIL")) private void clown$copiar(ServerPlayer v, boolean todo, CallbackInfo ci) { ((Portador) this).clown$lugar().setItem(0, Stand.puesto(v).copy()); }
}
