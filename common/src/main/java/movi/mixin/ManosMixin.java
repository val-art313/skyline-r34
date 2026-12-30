package movi.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import movi.client.Cliente;
import movi.core.Manos;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwingAnimationType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Las manos en primera persona. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class ManosMixin {
    @Unique private static final String ARMA = "submitArmWithItem(Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V";
    @Shadow private void submitPlayerArm(PoseStack s, SubmitNodeCollector c, int luz, float baja, float golpe, InteractionHand h, HumanoidArm l, PlayerRenderState p) { throw new AssertionError(); }
    @Unique private static HumanoidArm movi$lado(PlayerRenderState p, InteractionHand h) { HumanoidArm m = p.avatarRenderState.mainArm; return h == InteractionHand.MAIN_HAND ? m : m.getOpposite(); }
    /** El movimiento del juego se apaga: el golpe lo hace el mod (menos las lanzas). */
    @ModifyVariable(method = ARMA, at = @At("HEAD"), argsOnly = true, ordinal = 2) private float movi$sinGolpe(float g, PlayerRenderState p) { AvatarRenderState a = p.avatarRenderState; return Cliente.manos() == null || a == null || a.currentSwing != null && a.currentSwing.animation().type() != SwingAnimationType.WHACK ? g : 0; }
    @ModifyVariable(method = ARMA, at = @At("HEAD"), argsOnly = true, ordinal = 3) private float movi$guarda(float b, PlayerRenderState p, FirstPersonHandsAndItemsRenderState f, float pt, float x, InteractionHand h, float g, ItemStack s) { Manos m = Cliente.manos(); return m == null || s.isEmpty() ? b : b + m.guarda * 1.6F; }
    @Inject(method = ARMA, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER)) private void movi$mueve(PlayerRenderState p, FirstPersonHandsAndItemsRenderState f, float pt, float x, InteractionHand h, float g, ItemStack i, float b, PoseStack s, SubmitNodeCollector c, int luz, CallbackInfo ci) { Cliente.mano(s, movi$lado(p, h) == HumanoidArm.RIGHT); }
    /** La otra mano, vacia, al correr, cubrirse o trepar; y las dos si lo que llevaba esta guardado. */
    @Inject(method = "submitHandsWithItems", at = @At("TAIL")) private void movi$otra(float pt, PoseStack s, SubmitNodeCollector c, PlayerRenderState p, FirstPersonHandsAndItemsRenderState f, CallbackInfo ci) {
        Manos m = Cliente.manos(); if (m == null || p.avatarRenderState == null || f.isScoping || p.avatarRenderState.isInvisible || p.avatarRenderState.isUsingItem) return;
        for (InteractionHand h : InteractionHand.values()) { boolean llena = !(h == InteractionHand.MAIN_HAND ? f.mainHandItem : f.offHandItem).isEmpty(); if (h == InteractionHand.MAIN_HAND && !llena) continue; float w = llena ? m.guarda : m.otra; if (w < .02F) continue; HumanoidArm l = movi$lado(p, h); s.pushPose(); Cliente.mano(s, l == HumanoidArm.RIGHT); submitPlayerArm(s, c, p.avatarRenderState.lightCoords, 1 - w, 0, h, l, p); s.popPose(); }
    }
    @Inject(method = "submitPlayerArm", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;submitPlayerHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/world/entity/HumanoidArm;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;)V")) private void movi$largo(PoseStack s, SubmitNodeCollector c, int luz, float b, float g, InteractionHand h, HumanoidArm l, PlayerRenderState p, CallbackInfo ci) { Manos m = Cliente.manos(); if (m == null || m.largo <= 1.001F) return; s.translate(0, .75F, 0); s.scale(1, m.largo, 1); s.translate(0, -.75F, 0); }
}
