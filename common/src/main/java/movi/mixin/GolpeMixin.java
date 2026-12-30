package movi.mixin;

import movi.client.Cliente;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class GolpeMixin { @Inject(method = "swing", at = @At("RETURN")) private void movi$golpe(InteractionHand h, SwingAnimation a, boolean todos, CallbackInfoReturnable<Boolean> ci) { if (ci.getReturnValueZ() && (Object) this instanceof Avatar v && v.level().isClientSide()) Cliente.golpe(v, h, a.type()); } }
