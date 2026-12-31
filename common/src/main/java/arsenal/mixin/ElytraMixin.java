package arsenal.mixin;

import arsenal.cliente.Lleva;
import arsenal.cliente.Porte;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** La elytra gira con el torso cuando se pone de perfil. */
@Mixin(value = WingsLayer.class, priority = 1500)
abstract class ElytraMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER), require = 0)
    private void arsenal$espalda(PoseStack p, SubmitNodeCollector out, int luz, HumanoidRenderState s, float a, float b, CallbackInfo ci) { if (s instanceof Lleva l) { Porte q = l.arsenal$porte(); if (q != null && q.arma != null && q.perfil != 0) p.rotate(new Quaternionf().rotationY(q.perfil)); } }
}
