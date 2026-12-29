package arena.mixin;

import arena.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Unique private boolean arena$dentro;
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true) private void arena$golpe(ServerLevel n, DamageSource s, float a, CallbackInfoReturnable<Boolean> ci) {
        ServerPlayer p = (ServerPlayer) (Object) this; Manto m = ((Portador) p).arena$manto(); if (arena$dentro || m == null || m.isRemoved() || p.hasInfiniteMaterials()) return; float q = m.golpe(p, s, a); if (q == a) return; if (q <= 0) { ci.setReturnValue(false); return; }
        arena$dentro = true; try { ci.setReturnValue(p.hurtServer(n, s, q)); } finally { arena$dentro = false; }
    }
    @Inject(method = "restoreFrom", at = @At("TAIL")) private void arena$copiar(ServerPlayer v, boolean todo, CallbackInfo ci) { ((Portador) this).arena$caja().setItem(0, Arena.puesta(v).copy()); }
}
