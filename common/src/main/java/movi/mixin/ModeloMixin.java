package movi.mixin;

import movi.client.Dibujo;
import movi.client.Postura;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class ModeloMixin { @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL")) private void movi$pose(HumanoidRenderState s, CallbackInfo ci) { if (s instanceof Postura p && p.movi$activa()) Dibujo.posar((HumanoidModel<?>) (Object) this, p.movi$pose()); } }
