package cuerpovivo.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import cuerpovivo.cliente.Convive;
import cuerpovivo.cliente.Dibujo;
import cuerpovivo.cliente.Llevado;
import cuerpovivo.nucleo.Pose;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** La muneca gira lo que se lleva en la mano. */
@Mixin(PlayerModel.class)
abstract class AgarreMixin {
    @Inject(method = "translateToHand(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At("TAIL"))
    private void vivo$mano(AvatarRenderState s, HumanoidArm l, PoseStack p, CallbackInfo ci) { Llevado q = (Llevado) s; if (!q.vivo$activo()) return; int i = l == HumanoidArm.RIGHT ? 0 : 1; Pose o = q.vivo$pose(); if (Convive.brazoTomado(s) == i) return; Dibujo.muneca(p, o.muneca[i] * o.peso * o.brazo[i] * Convive.lugar(s)); }
}
