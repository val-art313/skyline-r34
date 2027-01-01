package agujero.mixin;

import agujero.Diario;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class JugadorMixin {
    @Inject(method = "attack", at = @At("HEAD"))
    private void agujero$pega(Entity e, CallbackInfo ci) { if (!e.level().isClientSide()) Diario.ser(e); }
    @Inject(method = "interactOn", at = @At("HEAD"))
    private void agujero$usa(Entity e, InteractionHand h, Vec3 v, CallbackInfoReturnable<InteractionResult> ci) { if (!e.level().isClientSide()) Diario.ser(e); }
}
