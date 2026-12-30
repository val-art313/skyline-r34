package movi.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import movi.client.Dibujo;
import movi.client.Doblable;
import movi.client.Postura;
import movi.core.Doblez;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lo que se lleva en la mano sigue al antebrazo doblado. */
@Mixin(PlayerModel.class)
abstract class AgarreMixin {
    @Inject(method = "translateToHand(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At("TAIL"))
    private void movi$mano(AvatarRenderState s, HumanoidArm l, PoseStack p, CallbackInfo ci) { Postura q = (Postura) s; if (!q.movi$activa()) return; float a = ((Doblable) (Object) ((HumanoidModel<?>) (Object) this).getArm(l)).movi$angulo(); Dibujo.punta(p, a, Doblez.CODO, 10, l == HumanoidArm.RIGHT ? q.movi$pose().munD : q.movi$pose().munI); }
}
