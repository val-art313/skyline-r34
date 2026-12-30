package movi.mixin;

import movi.Movi;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Cubrirse con los brazos frena la mitad del golpe. */
@Mixin(ServerPlayer.class)
abstract class DanioMixin { @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true) private float movi$frena(float d, ServerLevel n, DamageSource s) { return Movi.golpe((ServerPlayer) (Object) this, s, d); } }
